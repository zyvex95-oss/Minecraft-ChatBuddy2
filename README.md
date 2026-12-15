# ChatDummy

ChatDummy is a **fully offline**, client-side Fabric mod for Minecraft Java 1.21.11. Type messages in Minecraft chat and get replies from a small built-in chatbot. No AI account, API key, internet connection, or external service is needed.

## In-game commands

- `!dummy hello` — talk to the bot.
- `!dummy help` — show help.
- `!dummy clear` — clear its tiny session memory.

Ordinary chat messages still go to the server. Messages beginning with `!dummy` are handled locally and are **not sent to the multiplayer server**.

## What it can do

It recognizes common greetings, small talk, thanks, goodbyes, simple Minecraft topics, jokes, and a few other phrases. It can remember a name during the current game session.

**Important limitation:** ChatDummy is a simple rule-based chatbot, not an AI. It does not truly understand arbitrary messages, and its replies are selected from built-in patterns. Its responses are intentionally limited.

## Requirements

- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API for 1.21.11
- Java 21

## Install

1. Install Fabric Loader for Minecraft 1.21.11.
2. Launch the Fabric profile once so Minecraft creates its folders.
3. Download the `chatdummy-1.0.0.jar` file from the successful GitHub Actions build artifact.
4. Put the JAR in your Minecraft game's `mods` folder. Keep Fabric API there too.
5. Launch Minecraft using the Fabric profile and type `!dummy help` in chat.

## Build from source

Use Java 21 and run:

```bash
gradle build
```

The mod JAR is created in `build/libs/`.
