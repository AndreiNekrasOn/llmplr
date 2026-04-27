package ru.andnekon.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class OllamaClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient;
    private final String baseUrl;
    private final String model;
    private final String apiKey;

    public OllamaClient(Properties config) {
        this.baseUrl = config.getProperty(ConfigService.LLM_API_URL_PROP_NAME);
        this.model = config.getProperty(ConfigService.LLM_MODEL_PROP_NAME);
        this.apiKey = ConfigService.getApiKey(config);

        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    }

    public List<String> generatePlaylist(String systemPrompt) throws IOException, InterruptedException {
        String endpoint = baseUrl.replaceFirst("/+$", "") + "/chat/completions";

        ObjectNode root = MAPPER.createObjectNode();
        root.put("model", model);
        root.putObject("response_format").put("type", "json_object");

        ArrayNode messages = root.putArray("messages");
        ObjectNode systemMessage = messages.addObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);

        String requestBody = MAPPER.writeValueAsString(root);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
            .uri(URI.create(endpoint))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody));

        if (this.apiKey != null && !this.apiKey.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer " + this.apiKey);
        }

        HttpRequest request = requestBuilder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("LLM API error " + response.statusCode() + ": " + response.body());
        }

        return parseJsonResponse(response.body());
    }

    private List<String> parseJsonResponse(String responseBody) throws IOException {
        JsonNode root = MAPPER.readTree(responseBody);
        JsonNode choices = root.path("choices");

        if (choices.isEmpty() || !choices.get(0).has("message")) {
            throw new IOException("Unexpected LLM response structure");
        }

        String content = choices.get(0).path("message").path("content").asText();

        // Strip markdown code fences
        content = content.replace("```json", "").replace("```", "").trim();

        JsonNode jsonNode = MAPPER.readTree(content);
        JsonNode arrayNode = null;

        // 1️⃣ Explicitly check for the key we requested
        if (jsonNode.isObject() && jsonNode.has("playlist")) {
            arrayNode = jsonNode.get("playlist");
        }
        // 2️⃣ Fallback: LLM ignores instructions and returns raw array
        else if (jsonNode.isArray()) {
            arrayNode = jsonNode;
        }
        // 3️⃣ Fallback: LLM wraps array under a random key
        else {
            arrayNode = findFirstArray(jsonNode);
        }

        if (arrayNode == null || !arrayNode.isArray()) {
            System.err.println("⚠️ Failed to extract array. Parsed JSON:\n" + jsonNode.toPrettyString());
            throw new IOException("LLM response did not contain a valid playlist array");
        }

        List<String> titles = new ArrayList<>();
        for (JsonNode node : arrayNode) {
            if (node.isTextual()) {
                titles.add(node.asText());
            }
        }
        return titles;
    }

    /**
     * Recursively searches the JSON tree for the first ArrayNode.
     * Handles LLM hallucinations like {"random_key": [...]}
     */
    private JsonNode findFirstArray(JsonNode node) {
        if (node.isArray()) {
            return node;
        }
        if (node.isObject()) {
            for (JsonNode child : node) {
                JsonNode found = findFirstArray(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

}
