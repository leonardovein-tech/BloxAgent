BloxAgent

BloxAgent is an Android AI agent application for Roblox development. It is based on "DroidAgent" (https://github.com/muzhou07/DroidAgent) and adds specialized agents for different development tasks.

Features

- Coordinator: Handles requests and delegates tasks to other agents.
- Builder: Assists with building and modeling in Roblox.
- Coder: Handles scripting and code-related tasks.
- Polisher: Helps improve and refine projects.
- Independent model settings: Each agent can use its own AI model and API configuration.
- Rustudio Android MCP: Connects agents to through Rustudio.

Download

Download the latest APK from the "Releases" (../../releases) page.

Configuration

AI Models

Each agent has separate settings for its API endpoint, API key, model, and system prompt.

Rustudio MCP

BloxAgent supports Rustudio through Streamable HTTP.

- Rustudio Android GitHub: https://github.com/GoyDevv/Rustudio-Android

To connect:

1. Open Settings → MCP Servers.
2. Add your Rustudio MCP endpoint.
3. Configure the required authorization header.
4. Test the connection.

Credits

BloxAgent is a fork of "DroidAgent" (https://github.com/muzhou07/DroidAgent), created by muzhou07.

License

BloxAgent is licensed under the MIT License. See the "LICENSE" (LICENSE) file for details.
