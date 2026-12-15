package com.zyvex.chatdummy;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ChatDummyClient implements ClientModInitializer {
    private static final String PREFIX = "!dummy";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "ChatDummy-AI");
        thread.setDaemon(true);
        return thread;
    });
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private static final List<JsonObject> HISTORY = new ArrayList<>();
    private static final int MAX_HISTORY_MESSAGES = 20;
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("chatdummy.json");

    private static Settings settings;

    @Override
    public void onInitializeClient() {
        settings = loadSettings();

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!message.equals(PREFIX) && !message.startsWith(PREFIX + " ")) {
                return true;
            }

            String prompt = message.length() == PREFIX.length()
                    ? ""
                    : message.substring(PREFIX.length()).trim();

            if (prompt.equalsIgnoreCase("clear")) {
                HISTORY.clear();
                tell("Conversation cleared.");
            } else if (prompt.isBlank() || prompt.equalsIgnoreCase("help")) {
                tell("Use !dummy <message> to talk, or !dummy clear to reset the conversation.");
            } else {
                askDummy(prompt);
            }

            // Keep private prompts and replies out of the multiplayer server chat.
            return false;
        });

        System.out.println("[ChatDummy] Ready. Type !dummy <message> in chat.");
    }

    private static void askDummy(String prompt) {
        if (settings.apiKey.isBlank()) {
            tell("Not configured yet. Add your AI service URL, model, and API key to config/chatdummy.json.");
            return;
        }

        tell("Thinking...");
        WORKER.submit(() -> {
            try {
                HISTORY.add(message("user", prompt));

                JsonObject requestBody = new JsonObject();
                requestBody.addProperty("model", settings.model);

                JsonArray messages = new JsonArray();
                JsonObject system = message("system", settings.systemPrompt);
                messages.add(system);
                for (JsonObject item : HISTORY) {
                    messages.add(item);
                }
                requestBody.add("messages", messages);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(settings.endpoint))
                        .timeout(Duration.ofSeconds(60))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + settings.apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                        .build();

                HttpResponse<String> response = HTTP.send(
                        request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    HISTORY.remove(HISTORY.size() - 1);
                    tell("AI service returned HTTP " + response.statusCode()
                            + ". Check the endpoint, model, and account settings.");
                    return;
                }

                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                String reply = json.getAsJsonArray("choices")
                        .get(0).getAsJsonObject()
                        .getAsJsonObject("message")
                        .get("content").getAsString()
                        .trim();

                HISTORY.add(message("assistant", reply));
                while (HISTORY.size() > MAX_HISTORY_MESSAGES) {
                    HISTORY.remove(0);
                }

                tell(reply.isBlank() ? "(The AI returned an empty reply.)" : reply);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                tell("Request interrupted.");
            } catch (Exception exception) {
                tell("Couldn't reach the AI service. Check your internet and config/chatdummy.json.");
                System.err.println("[ChatDummy] Request failed: " + exception.getClass().getSimpleName());
            }
        });
    }

    private static JsonObject message(String role, String content) {
        JsonObject item = new JsonObject();
        item.addProperty("role", role);
        item.addProperty("content", content);
        return item;
    }

    private static void tell(String text) {
        String safeText = text.length() > 900 ? text.substring(0, 900) + "..." : text;
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (client.gui != null) {
                client.gui.getChat().addMessage(Component.literal("[ChatDummy] " + safeText));
            }
        });
    }

    private static Settings loadSettings() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.notExists(CONFIG_PATH)) {
                Settings defaults = new Settings();
                Files.writeString(CONFIG_PATH, defaults.toJson().toString());
                return defaults;
            }

            JsonObject json = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
            Settings loaded = new Settings();
            loaded.endpoint = json.has("endpoint") ? json.get("endpoint").getAsString() : loaded.endpoint;
            loaded.model = json.has("model") ? json.get("model").getAsString() : loaded.model;
            loaded.apiKey = json.has("apiKey") ? json.get("apiKey").getAsString() : "";
            loaded.systemPrompt = json.has("systemPrompt")
                    ? json.get("systemPrompt").getAsString()
                    : loaded.systemPrompt;
            return loaded;
        } catch (Exception exception) {
            System.err.println("[ChatDummy] Could not load config: " + exception.getMessage());
            return new Settings();
        }
    }

    private static final class Settings {
        private String endpoint = "https://api.openai.com/v1/chat/completions";
        private String model = "gpt-4o-mini";
        private String apiKey = "";
        private String systemPrompt =
                "You are ChatDummy, a friendly, concise Minecraft chat companion. "
                + "Reply naturally, keep most answers short, and remember the conversation context.";

        private JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("endpoint", endpoint);
            json.addProperty("model", model);
            json.addProperty("apiKey", apiKey);
            json.addProperty("systemPrompt", systemPrompt);
            return json;
        }
    }
}
