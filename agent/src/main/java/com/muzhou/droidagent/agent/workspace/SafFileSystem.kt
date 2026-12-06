package com.muzhou.droidagent.agent.workspace

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class SafFileSystem(
    private val context: Context,
    treeUri: Uri,
    override val writable: Boolean = true,
) : VirtualFileSystem {
    private val root: DocumentFile = DocumentFile.fromTreeUri(context, treeUri)
        ?: throw VfsException("Cannot open the SAF directory")
    private val rootUri: Uri = treeUri
    override val displayRoot: String = buildString {
        append(root.name ?: rootUri.authority ?: "SAF")
        append(" (")
        append(rootUri.authority ?: "saf")
        append(')')
    }

    override suspend fun list(rel: String): List<FsEntry> = withContext(Dispatchers.IO) {
        val parent = normalizeRelative(rel)
        val dir = resolve(parent) ?: throw VfsException("Directory does not exist: $rel")
        if (!dir.isDirectory) throw VfsException("Not a directory: $rel")
        dir.listFiles()
            .sortedWith(compareByDescending<DocumentFile> { it.isDirectory }.thenBy { (it.name ?: "").lowercase() })
            .map { doc ->
                FsEntry(
                    relPath = childRelative(parent, doc.name ?: "(unnamed)"),
                    name = doc.name ?: "(unnamed)",
                    isDirectory = doc.isDirectory,
                    size = doc.length(),
                    lastModified = doc.lastModified(),
                )
            }
    }

    override suspend fun readText(rel: String, maxBytes: Int): String = withContext(Dispatchers.IO) {
        val doc = resolve(normalizeRelative(rel)) ?: throw VfsException("File does not exist: $rel")
        if (doc.isDirectory) throw VfsException("This is a directory, not a file: $rel")
        if (doc.length() > maxBytes) {
            throw VfsException("File too large (${doc.length()} bytes); read it in chunks or use grep: $rel")
        }
        val input = context.contentResolver.openInputStream(doc.uri)
            ?: throw VfsException("Cannot read file: $rel")
        // 部分 SAF 提供方不返回文件大小（length=0），这里再按字节数硬限制，避免读入超大文件卡死。
        val buffer = ByteArray(maxBytes + 1)
        var total = 0
        input.use { stream ->
            while (total < buffer.size) {
                val read = stream.read(buffer, total, buffer.size - total)
                if (read <= 0) break
                total += read
            }
        }
        if (total > maxBytes) {
            throw VfsException("File too large; read it in chunks or use grep: $rel")
        }
        String(buffer, 0, total, Charsets.UTF_8)
    }

    override suspend fun writeText(rel: String, content: String) = withContext(Dispatchers.IO) {
        val normalized = normalizeRelative(rel)
        if (normalized == ".") throw VfsException("Cannot write to the workspace root directory")
        val parentPath = normalized.substringBeforeLast('/', ".")
        val name = normalized.substringAfterLast('/')
        val parent = resolveDirectory(parentPath, create = true)
            ?: throw VfsException("Cannot create directory: $parentPath")
        var doc = parent.findFile(name)
        if (doc != null && doc.isDirectory) throw VfsException("A directory with the same name already exists: $rel")
        if (doc == null) {
            doc = parent.createFile(mimeOf(name), name)
                ?: throw VfsException("Cannot create file: $rel")
        }
        val output = context.contentResolver.openOutputStream(doc.uri, "wt")
            ?: throw VfsException("Cannot write file: $rel")
        output.use { it.write(content.toByteArray(Charsets.UTF_8)) }
    }

    override suspend fun exists(rel: String): Boolean = withContext(Dispatchers.IO) {
        resolve(normalizeRelative(rel)) != null
    }

    override suspend fun isDirectory(rel: String): Boolean = withContext(Dispatchers.IO) {
        resolve(normalizeRelative(rel))?.isDirectory == true
    }

    override suspend fun delete(rel: String, recursive: Boolean): Boolean = withContext(Dispatchers.IO) {
        val normalized = normalizeRelative(rel)
        if (normalized == ".") throw VfsException("Cannot delete the workspace root directory")
        val doc = resolve(normalized) ?: return@withContext false
        if (doc.isDirectory && !recursive && doc.listFiles().isNotEmpty()) {
            throw VfsException("Directory is not empty and cannot be deleted: $rel")
        }
        if (doc.isDirectory && recursive) {
            doc.listFiles().forEach { deleteDocumentRecursive(it) }
        }
        doc.delete()
    }

    override suspend fun walk(rel: String, maxDepth: Int, maxEntries: Int): List<FsEntry> =
        withContext(Dispatchers.IO) {
            val startRel = normalizeRelative(rel)
            val start = resolve(startRel) ?: throw VfsException("Path does not exist: $rel")
            val results = ArrayList<FsEntry>()
            val queue = ArrayDeque<Pair<DocumentFile, Int>>()
            if (start.isDirectory) queue.add(start to 0) else {
                results.add(FsEntry(startRel, start.name ?: startRel, false, start.length(), start.lastModified()))
            }
            while (queue.isNotEmpty() && results.size < maxEntries) {
                val (dir, depth) = queue.removeFirst()
                if (depth >= maxDepth) continue
                val parentRel = relPathOf(dir)
                dir.listFiles().sortedBy { (it.name ?: "").lowercase() }.forEach { child ->
                    if (results.size >= maxEntries) return@forEach
                    val name = child.name ?: return@forEach
                    val childRel = childRelative(parentRel, name)
                    results.add(FsEntry(childRel, name, child.isDirectory, child.length(), child.lastModified()))
                    if (child.isDirectory) queue.add(child to depth + 1)
                }
            }
            results
        }

    private fun deleteDocumentRecursive(doc: DocumentFile) {
        if (doc.isDirectory) doc.listFiles().forEach { deleteDocumentRecursive(it) }
        doc.delete()
    }

    private fun resolve(rel: String): DocumentFile? {
        if (rel == ".") return root
        var current: DocumentFile = root
        for (segment in rel.split('/')) {
            if (segment.isEmpty()) continue
            val next = current.findFile(segment) ?: return null
            current = next
        }
        return current
    }

    private fun resolveDirectory(rel: String, create: Boolean): DocumentFile? {
        if (rel == ".") return root
        var current: DocumentFile = root
        for (segment in rel.split('/')) {
            if (segment.isEmpty()) continue
            var next = current.findFile(segment)
            if (next == null) {
                if (!create) return null
                next = current.createDirectory(segment) ?: return null
            }
            if (!next.isDirectory) return null
            current = next
        }
        return current
    }

    private fun relPathOf(doc: DocumentFile): String {
        val segments = ArrayList<String>()
        var current: DocumentFile? = doc
        while (current != null && current.uri != root.uri) {
            segments.add(current.name ?: "")
            val parentName = current.parentFile?.name ?: break
            val parent = current.parentFile
            if (parent == null) break
            if (parent.uri == root.uri) break
            current = parent
            if (segments.size > 64) break
        }
        segments.reverse()
        return segments.filter { it.isNotEmpty() }.joinToString("/").ifEmpty { "." }
    }

    private fun mimeOf(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "text/plain"
    }
}

object WorkspaceFactory {
    private const val EXTERNAL_AUTHORITY = "com.android.externalstorage.documents"

    fun create(context: Context, workspace: Workspace): VirtualFileSystem = when (workspace.kind) {
        WorkspaceKind.LOCAL, WorkspaceKind.EXTERNAL -> {
            val path = workspace.path ?: throw VfsException("Workspace path is empty")
            LocalFileSystem(File(path))
        }
        WorkspaceKind.SAF -> {
            val uri = workspace.uri?.let(Uri::parse) ?: throw VfsException("Workspace URI is empty")
            SafFileSystem(context, uri)
        }
    }

    fun realPath(workspace: Workspace): File? = when (workspace.kind) {
        WorkspaceKind.LOCAL, WorkspaceKind.EXTERNAL -> workspace.path?.let(::File)
        WorkspaceKind.SAF -> workspace.uri?.let(Uri::parse)?.let { safUriToFile(it) }
    }

    fun safUriToFile(uri: Uri): File? {
        if (uri.authority != EXTERNAL_AUTHORITY) return null
        if (!DocumentsContract.isTreeUri(uri)) return null
        val docId = runCatching { DocumentsContract.getTreeDocumentId(uri) }.getOrNull() ?: return null
        val type = docId.substringBefore(':', "")
        val relative = docId.substringAfter(':', "")
        val base = when {
            type.equals("primary", ignoreCase = true) ->
                android.os.Environment.getExternalStorageDirectory()
            type.equals("home", ignoreCase = true) ->
                File(android.os.Environment.getExternalStorageDirectory(), "Documents")
            type.matches(Regex("^[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}$")) -> File("/storage/$type")
            else -> return null
        }
        return if (relative.isBlank()) base else File(base, relative)
    }

    fun defaultWorkspace(context: Context): Workspace {
        val dir = File(context.filesDir, "workspaces/default")
        dir.mkdirs()
        return Workspace(
            id = "default",
            name = "Default workspace",
            kind = WorkspaceKind.LOCAL,
            path = dir.absolutePath,
            createdAt = System.currentTimeMillis(),
        )
    }

    fun createLocalWorkspace(context: Context, name: String): Workspace {
        val id = "ws_" + java.util.UUID.randomUUID().toString().take(8)
        val dir = File(File(context.filesDir, "workspaces"), id)
        if (!dir.mkdirs() && !dir.isDirectory) throw VfsException("Cannot create the local workspace directory")
        return Workspace(
            id = id,
            name = name.ifBlank { "Local workspace" },
            kind = WorkspaceKind.LOCAL,
            path = dir.absolutePath,
        )
    }

    fun createExternalWorkspace(name: String): Workspace {
        val safeName = name.ifBlank { "workspace" }
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim()
            .ifEmpty { "workspace" }
        val base = File(android.os.Environment.getExternalStorageDirectory(), "DroidAgent")
        val dir = base
        if (!dir.exists() && !dir.mkdirs()) {
            throw VfsException("Cannot create the shared storage directory. Grant \"All files access\" first.")
        }
        val id = "sh_" + java.util.UUID.randomUUID().toString().take(8)
        return Workspace(
            id = id,
            name = safeName,
            kind = WorkspaceKind.EXTERNAL,
            path = dir.absolutePath,
        )
    }

    fun locationLabel(workspace: Workspace): String = when (workspace.kind) {
        WorkspaceKind.LOCAL -> "App private · ${workspace.path.orEmpty()}"
        WorkspaceKind.EXTERNAL -> "Shared storage · ${workspace.path.orEmpty()}"
        WorkspaceKind.SAF -> "SAF · ${workspace.uri.orEmpty()}"
    }
}
