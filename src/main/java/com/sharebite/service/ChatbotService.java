package com.sharebite.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sharebite.i18n.I18nManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AI Chatbot service using java.net.http.HttpClient + Gson for LLM calls
 * (reading API key from SHAREBITE_AI_API_KEY env var) with a HashMap offline FAQ fallback.
 */
public class ChatbotService {
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private final Gson gson = new Gson();
    private final Map<String, String> offlineFaq = new LinkedHashMap<>();

    public ChatbotService() {
        offlineFaq.put("donate", "To donate surplus food: 1) Log in as Donor, 2) Fill in food name, veg/non-veg, servings & best-before time, 3) Tick the food-safety checklist, 4) Click 'Post Surplus Food'.");
        offlineFaq.put("claim", "To receive food: Log in as Receiver (Old Age Home / Orphanage / NGO), filter by distance or food type, and click 'Claim Food'.");
        offlineFaq.put("near", "Use the Receiver Dashboard or click 'Open Map' to see all available food sorted nearest-first via the Haversine distance formula.");
        offlineFaq.put("safety", "Food Safety Tips: Keep hot food above 60°C or chilled below 5°C, use clean covered containers, and never post food older than 4-6 hours unless refrigerated.");
        offlineFaq.put("deliver", "Delivery Partners can toggle 'Available for Pickups', accept nearest tasks, and update status from PICKED_UP to DELIVERED.");
    }

    public boolean isOnlineAiConfigured() {
        String key = System.getenv("SHAREBITE_AI_API_KEY");
        return key != null && !key.isBlank();
    }

    public String ask(String userMessage) {
        String apiKey = System.getenv("SHAREBITE_AI_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return callOpenAi(apiKey, userMessage);
            } catch (Exception e) {
                return offlineReply(userMessage) + "\n\n(Offline FAQ fallback — online AI unreachable: " + e.getMessage() + ")";
            }
        }
        return offlineReply(userMessage);
    }

    private String callOpenAi(String apiKey, String userMessage) throws Exception {
        String langName = I18nManager.getCurrentLanguage().getNativeName();
        String systemPrompt = "You are ShareBite Helper, a friendly assistant for a surplus food redistribution app. "
                + "Explain how to donate, receive, and deliver food, and share concise food-safety tips. "
                + "Reply in " + langName + ".";

        JsonObject sysMsg = new JsonObject();
        sysMsg.addProperty("role", "system");
        sysMsg.addProperty("content", systemPrompt);

        JsonObject usrMsg = new JsonObject();
        usrMsg.addProperty("role", "user");
        usrMsg.addProperty("content", userMessage);

        JsonArray messages = new JsonArray();
        messages.add(sysMsg);
        messages.add(usrMsg);

        JsonObject payload = new JsonObject();
        payload.addProperty("model", "gpt-4o-mini");
        payload.add("messages", messages);
        payload.addProperty("max_tokens", 250);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_URL))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(payload)))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            JsonObject json = gson.fromJson(response.body(), JsonObject.class);
            return json.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString().trim();
        }
        throw new IllegalStateException("HTTP " + response.statusCode());
    }

    public String offlineReply(String query) {
        if (query == null || query.isBlank()) {
            return "Hello! Ask me how to donate food, find food near you, deliver meals, or check food-safety tips.";
        }
        String q = query.toLowerCase();
        for (Map.Entry<String, String> entry : offlineFaq.entrySet()) {
            if (q.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return "ShareBite connects surplus food from hotels, caterers, and events with old age homes and orphanages. "
                + "Try asking about 'donate', 'claim', 'near me', 'deliver', or 'safety'!";
    }
}
