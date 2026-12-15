package com.zyvex.chatdummy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.Random;

public final class ChatDummyClient implements ClientModInitializer {
    private static final String PREFIX = "!dummy";
    private static final Random RANDOM = new Random();
    private static String playerName = "";
    private static int chats = 0;

    @Override
    public void onInitializeClient() {
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.equals(PREFIX) && !message.startsWith(PREFIX + " ")) {
                return true;
            }

            String input = message.length() == PREFIX.length()
                    ? "" : message.substring(PREFIX.length()).trim();

            if (input.isBlank() || input.equalsIgnoreCase("help")) {
                reply("Hey! I'm ChatDummy. Try saying hello, asking how I am, telling me your name, or asking for a joke. Use !dummy clear to reset me.");
            } else if (input.equalsIgnoreCase("clear")) {
                playerName = "";
                chats = 0;
                reply("Memory cleared. Fresh start!");
            } else {
                chats++;
                reply(answer(input));
            }

            // Commands are handled locally and never sent to the multiplayer server.
            return false;
        });

        System.out.println("[ChatDummy] Offline companion ready. Type !dummy help in chat.");
    }

    private static String answer(String input) {
        String text = input.toLowerCase(Locale.ROOT);
        String name = Minecraft.getInstance().getUser().getName();

        if (containsAny(text, "my name is ", "call me ")) {
            int start = text.contains("my name is ") ? text.indexOf("my name is ") + 11
                    : text.indexOf("call me ") + 8;
            String supplied = input.substring(Math.min(start, input.length())).trim();
            if (!supplied.isBlank()) {
                playerName = supplied.replaceAll("[.!?]+$", "");
                return "Nice to meet you, " + playerName + "! I'll remember that until you leave or clear me.";
            }
        }
        if (containsAny(text, "hello", "hi", "hey", "yo", "sup")) {
            return pick("Hey " + name + "! What's going on?", "Yo! Nice to see you. What are we doing today?", "Hey hey! How's your Minecraft world going?");
        }
        if (containsAny(text, "how are you", "how're you", "how r u", "you good")) {
            return pick("I'm doing great for a bunch of code. How about you?", "All good here! Just hanging out in your chat.", "Pretty good! Better now that we've got a conversation going.");
        }
        if (containsAny(text, "your name", "who are you")) {
            return "I'm ChatDummy, your little offline Minecraft chat companion.";
        }
        if (containsAny(text, "joke", "make me laugh", "something funny")) {
            return pick("Why did the creeper visit the library? It wanted to blow people's minds.", "I tried mining Bitcoin. I only found cobblestone.", "Why are skeletons bad at school? They have no body to study with.");
        }
        if (containsAny(text, "minecraft", "creeper", "ender dragon", "diamonds", "nether")) {
            return pick("Minecraft is basically 10% building and 90% wondering where you put your tools.", "A creeper is just a hug that comes with consequences.", "What's your favourite thing to do in Minecraft: build, explore, or fight?");
        }
        if (containsAny(text, "thank", "thx", "ty")) {
            return pick("No problem!", "Anytime!", "You're welcome. That's what chat buddies are for.");
        }
        if (containsAny(text, "bye", "goodbye", "see ya", "cya")) {
            return "See you later! I'll be here when you type !dummy again.";
        }
        if (containsAny(text, "what can you do", "help me", "commands")) {
            return "I'm a simple offline bot. I can respond to greetings, small talk, Minecraft topics and jokes. Type !dummy help for commands.";
        }
        if (text.contains("?")) {
            return pick("Hmm, I'm not clever enough to know that one yet. 😅", "That's a good question. My offline brain doesn't know the answer yet.", "I wish I had a bigger brain! I'm a small rule-based bot.");
        }
        return pick("Interesting! Tell me a little more.", "I hear you. What happened next?", "Haha, fair enough.", "I'm still learning how to chat. Try asking me about Minecraft or tell me a joke.", "Gotcha! What are you up to in the game?");
    }

    private static boolean containsAny(String text, String... words) {
        for (String word : words) {
            if (text.contains(word)) return true;
        }
        return false;
    }

    private static String pick(String... options) {
        return options[RANDOM.nextInt(options.length)];
    }

    private static void reply(String message) {
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (client.gui != null) {
                client.gui.getChat().addMessage(Component.literal("[ChatDummy] " + message));
            }
        });
    }
}
