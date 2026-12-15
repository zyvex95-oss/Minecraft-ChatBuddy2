# ChatDummy

A client-side Fabric mod for Minecraft Java 1.21.11. Chat with an AI companion without sending your private prompts to the multiplayer server.

## In-game use

- Type `!dummy hello` in the Minecraft chat to send a message to ChatDummy.
- Type `!dummy clear` to clear its conversation memory.
- Type `!dummy help` for the in-game help message.
- Messages beginning with `!dummy` are intercepted locally and are **not sent to the server**. Ordinary chat works normally.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API for 1.21.11
- Java 21

## AI service configuration

On the first launch, ChatDummy creates `config/chatdummy.json`. Set its `endpoint`, `model`, and `apiKey` to values from an AI service that supports the OpenAI Chat Completions-compatible request format.

Example structure:

```json
{
  "endpoint": "https://api.openai.com/v1/chat/completions",
  "model": "gpt-4o-mini",
  "apiKey": "PUT_YOUR_KEY_IN_THIS_LOCAL_FILE",
  "systemPrompt": "You are ChatDummy, a friendly Minecraft chat companion. Keep replies concise."
}
```

**Important:** ChatGPT Plus/Free access is not an API key, and API usage may be billed separately. Have a parent or guardian help choose and configure an AI service/account where required. Never post your API key in GitHub, screenshots, or chat. The key stays in the local config file and is not included in this repository.

The first version uses a configurable AI endpoint. It does not connect to this ChatGPT conversation or inherit its memories.

## Build

Use Java 21 and Gradle 9.2.1:

```bash
gradle build
```

The mod JAR is created in `build/libs/`.
