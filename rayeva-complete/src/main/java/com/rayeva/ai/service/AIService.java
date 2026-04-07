package com.rayeva.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rayeva.ai.model.AIlog;
import com.rayeva.ai.repository.LogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class AIService {

    @Autowired
    private LogRepository logRepo;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${openai.api.key}")
    private String apiKey;

    /**
     * Sends a prompt to OpenAI and returns the raw response body (full JSON).
     * Also persists the prompt + response to the AIlog table.
     */
    public String generateAI(String prompt) throws Exception {

        // Escape the prompt so it is safe inside a JSON string literal
        String escapedPrompt = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");

        String body = """
                {
                  "model": "gpt-4o-mini",
                  "messages": [{"role": "user", "content": "%s"}],
                  "temperature": 0.3
                }
                """.formatted(escapedPrompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String responseBody = response.body();

        // Persist to audit log
        AIlog log = new AIlog();
        log.setPrompt(prompt);
        log.setResponse(responseBody);
        logRepo.save(log);

        return responseBody;
    }

    /**
     * Extracts the assistant's text content from an OpenAI chat-completion JSON response.
     * Returns the raw response body as a fallback if parsing fails.
     */
    public String extractContent(String openAiResponseBody) {
        try {
            JsonNode root = objectMapper.readTree(openAiResponseBody);
            return root
                    .path("choices").get(0)
                    .path("message")
                    .path("content")
                    .asText();
        } catch (Exception e) {
            // Return the full body so callers can inspect what went wrong
            return openAiResponseBody;
        }
    }

    /**
     * Convenience: call OpenAI and immediately return the extracted text content.
     */
    public String generateAndExtract(String prompt) throws Exception {
        String rawResponse = generateAI(prompt);
        return extractContent(rawResponse);
    }
}
