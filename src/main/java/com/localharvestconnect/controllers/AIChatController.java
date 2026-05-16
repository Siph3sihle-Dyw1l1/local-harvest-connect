package com.localharvestconnect.controllers;

import com.localharvestconnect.services.UserService;
import com.localharvestconnect.models.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.Map;

/**
 * AIChatController — Proxies Groq LLaMA-3 chat requests server-side.
 *
 * Exposes POST /api/chat so the frontend never exposes the API key. The
 * controller injects the logged-in username and a page-specific system prompt
 * before forwarding to Groq.
 *
 * Required in application.properties (or env.properties):
 * groq.api.key=${GROQ_API_KEY}
 */
@RestController
@RequestMapping("/api/chat")
public class AIChatController {

    private final UserService userService;

    @Value("${groq.api.key}")
    private String groqApiKey;

    private static final String GROQ_URL
            = "https://api.groq.com/openai/v1/chat/completions";
    private static final String GROQ_MODEL = "llama3-8b-8192";

    public AIChatController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /api/chat
     *
     * Expected JSON body: { "message": "user message text", "page": "admin" |
     * "farmer" | "marketplace" }
     *
     * Returns: { "reply": "assistant response text" }
     */
    @PostMapping
    public ResponseEntity<?> chat(
            @RequestBody Map<String, String> body,
            Authentication auth) {

        Map<String, String> requestBodyMap = body != null ? body : Collections.emptyMap();
        String userMessage = requestBodyMap.getOrDefault("message", "").trim();
        String page = requestBodyMap.getOrDefault("page", "general").trim();

        if (userMessage.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Message cannot be empty."));
        }

        // Resolve the logged-in user's display name
        String username = auth != null && auth.getName() != null ? auth.getName() : "User";
        String fullName = username;
        try {
            User user = userService.findByUsername(username);
            if (user != null && user.getFullName() != null) {
                fullName = user.getFullName();
            }
        } catch (RuntimeException ignored) {
            /* use username as fallback */ }

        String systemPrompt = buildSystemPrompt(page, fullName);

        // Build the Groq request JSON manually (no extra dependency needed)
        String requestBody = """
                {
                  "model": "%s",
                  "max_tokens": 512,
                  "messages": [
                    {"role": "system", "content": %s},
                    {"role": "user",   "content": %s}
                  ]
                }
                """.formatted(
                GROQ_MODEL,
                jsonString(systemPrompt),
                jsonString(userMessage)
        );

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GROQ_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response
                    = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return ResponseEntity.status(502)
                        .body(Map.of("error", "AI service returned an error. Please try again."));
            }

            // Extract content from Groq JSON response
            String responseBody = response.body();
            String reply = extractContent(responseBody);
            return ResponseEntity.ok(Map.of("reply", reply));

        } catch (IOException e) {
            return ResponseEntity.status(503)
                    .body(Map.of("error", "Could not reach the AI service: " + e.getMessage()));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(503)
                    .body(Map.of("error", "AI request was interrupted: " + e.getMessage()));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    /**
     * Builds a page-specific system prompt so the chatbot gives relevant advice
     * depending on which page the user is on.
     */
    private String buildSystemPrompt(String page, String fullName) {
        String base = """
                You are HarvestBot, the friendly AI assistant for Local Harvest Connect — \
                a South African agri-marketplace connecting farmers and buyers. \
                The user's name is %s. \
                Always greet them by name in your first sentence if this is the start of a conversation. \
                Keep answers concise (3–5 sentences), helpful, and relevant to agriculture, \
                local produce, and the platform's features. \
                Do not make up data; if you are unsure, say so politely.
                """.formatted(fullName);

        String pageContext = switch (page.toLowerCase()) {
            case "admin" ->
                """
                    The user is currently on the ADMIN dashboard. \
                    They can verify or reject farmer registrations, edit farmer profiles, \
                    view four types of management reports (Procurement Log, Market Supply, \
                    Farmer Performance, Management Summary), and monitor all orders. \
                    Help them understand admin workflows, approve/reject decisions, \
                    or interpret report data.
                    """;
            case "farmer" ->
                """
                    The user is currently on the FARMER dashboard. \
                    They can add produce listings (with an AI-suggested price), \
                    manage existing listings, view incoming buyer orders, \
                    approve or reject orders, and see analytics for their produce. \
                    Help them with pricing strategy, listing best practices, \
                    order management, and understanding their analytics.
                    """;
            case "marketplace" ->
                """
                    The user is currently on the MARKETPLACE (buyer) page. \
                    They can browse produce listings, search by keyword, filter by \
                    category or price range, add items to their cart, and submit orders. \
                    Help them find produce, understand pricing, place orders, \
                    and navigate the marketplace.
                    """;
            default ->
                "The user is navigating the Local Harvest Connect platform.";
        };

        return base + "\n\nPage context: " + pageContext;
    }

    /**
     * Escapes a Java string for safe embedding in a JSON literal. Wraps result
     * in double quotes.
     */
    private String jsonString(String s) {
        return "\"" + s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                + "\"";
    }

    /**
     * Minimal JSON parser — extracts the text inside choices[0].message.content
     * from the Groq response. Uses simple string search to avoid pulling in a
     * JSON library.
     */
    private String extractContent(String json) {
        String marker = "\"content\":";
        int idx = json.lastIndexOf(marker);
        if (idx == -1) {
            return "Sorry, I could not generate a response.";
        }
        int start = json.indexOf('"', idx + marker.length()) + 1;
        int end = json.indexOf('"', start);
        // Handle escaped quotes inside content
        while (end > 0 && json.charAt(end - 1) == '\\') {
            end = json.indexOf('"', end + 1);
        }
        if (start <= 0 || end <= start) {
            return "Sorry, I could not parse the response.";
        }
        return json.substring(start, end)
                .replace("\\n", "\n")
                .replace("\\\"", "\"");
    }
}
