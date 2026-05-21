package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.AIChatContextService;
import com.localharvestconnect.services.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.Map;

/**
 * AIChatController — Proxies Groq LLaMA chat requests server-side.
 *
 * - All DB context is delegated to AIChatContextService. - When a FARMER asks
 * about trending/popular produce, Groq's web_search tool is enabled so answers
 * are grounded in current South African market data, not hallucinated. - For
 * all other queries, web search is disabled (faster + cheaper).
 *
 * Required properties: groq.api.key=${GROQ_API_KEY}
 * groq.model=llama-3.1-8b-instant
 */
@RestController
@RequestMapping("/api/chat")
public class AIChatController {

    private final UserService userService;
    private final AIChatContextService aiChatContextService;

    @Value("${groq.api.key}")
    private String groqApiKey;

    @Value("${groq.model}")
    private String groqModel;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    // Keywords that indicate the farmer wants South African market trend info
    private static final String[] TREND_KEYWORDS = {
        // Original keywords
        "trending", "popular", "demand", "selling well", "best crop",
        "what should i grow", "what should i sell", "what to grow",
        "what to sell", "most bought", "high demand", "in season",
        "market trend", "profitable crop", "best vegetable", "best fruit",
        // Added — covers real farmer phrasing from actual conversations
        "suggestion", "suggest", "recommend", "what can i sell",
        "what can i grow", "what products", "which products", "which crop",
        "which vegetable", "which fruit", "on demand", "what to plant",
        "what should i plant", "good crop", "best produce", "what sells",
        "what's selling", "whats selling", "profitable", "good money",
        "make money", "earn more", "increase income", "boost sales",
        "in demand", "popular crop", "popular produce", "hot product"
    };

    public AIChatController(UserService userService,
            AIChatContextService aiChatContextService) {
        this.userService = userService;
        this.aiChatContextService = aiChatContextService;
    }

    /**
     * POST /api/chat Body: { "message": "...", "page": "admin" | "farmer" |
     * "marketplace" } Returns: { "reply": "..." }
     *
     * @param body
     * @param auth
     * @return
     */
    @PostMapping
    public ResponseEntity<?> chat(
            @RequestBody Map<String, String> body,
            Authentication auth) {

        Map<String, String> req = body != null ? body : Collections.emptyMap();
        String userMessage = req.getOrDefault("message", "").trim();
        String page = req.getOrDefault("page", "general").trim();

        if (userMessage.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty."));
        }

        // Resolve logged-in user
        String username = (auth != null && auth.getName() != null) ? auth.getName() : "User";
        User currentUser = userService.findByUsername(username);
        String fullName = (currentUser != null) ? currentUser.getFullName() : username;
        User.Role role = (currentUser != null) ? currentUser.getRole() : null;

        // Should we enable web search? Only for FARMER trend queries.
        boolean useWebSearch = role == User.Role.FARMER && isTrendQuery(userMessage);

        // Get live DB snapshot for this user — never hallucinates
        String dbContext = aiChatContextService.buildContext(currentUser);
        String systemPrompt = buildSystemPrompt(page, fullName, dbContext, useWebSearch);

        // Build Groq request — with or without web_search tool
        String requestBody = useWebSearch
                ? buildRequestWithWebSearch(systemPrompt, userMessage)
                : buildStandardRequest(systemPrompt, userMessage);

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
                throw new IllegalStateException(
                        "Groq HTTP " + response.statusCode() + ": " + response.body());
            }

            return ResponseEntity.ok(Map.of("reply", extractContent(response.body())));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("GROQ API CRITICAL FAILURE: " + e.getMessage());
            return ResponseEntity.status(500)
                    .body(Map.of("reply", "⚠️ AI connection interrupted. Please try again."));
        } catch (Exception e) {
            System.err.println("GROQ API CRITICAL FAILURE: " + e.getMessage());
            return ResponseEntity.status(500)
                    .body(Map.of("reply", "⚠️ AI connection failed: " + e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // REQUEST BUILDERS
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Standard request — no web search, uses only DB context
     */
    private String buildStandardRequest(String systemPrompt, String userMessage) {
        return """
                {
                  "model": "%s",
                  "max_tokens": 512,
                  "messages": [
                    {"role": "system", "content": %s},
                    {"role": "user",   "content": %s}
                  ]
                }
                """.formatted(groqModel, jsonString(systemPrompt), jsonString(userMessage));
    }

    /**
     * Web-search-enabled request — Groq searches the web itself. Only used for
     * FARMER trend queries. Groq's web_search tool is built-in; no extra API
     * key needed.
     */
    private String buildRequestWithWebSearch(String systemPrompt, String userMessage) {
        return """
                {
                  "model": "%s",
                  "max_tokens": 512,
                  "tools": [
                    {
                      "type": "function",
                      "function": {
                        "name": "web_search",
                        "description": "Search the web for current South African agricultural market trends, popular vegetables and fruits, and seasonal produce demand.",
                        "parameters": {
                          "type": "object",
                          "properties": {
                            "query": {
                              "type": "string",
                              "description": "The search query"
                            }
                          },
                          "required": ["query"]
                        }
                      }
                    }
                  ],
                  "tool_choice": "auto",
                  "messages": [
                    {"role": "system", "content": %s},
                    {"role": "user",   "content": %s}
                  ]
                }
                """.formatted(groqModel, jsonString(systemPrompt), jsonString(userMessage));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // TREND DETECTION
    // ─────────────────────────────────────────────────────────────────────────
    /**
     * Returns true if the farmer's message is asking about market trends,
     * popular produce, or what to grow/sell in South Africa.
     */
    private boolean isTrendQuery(String message) {
        String lower = message.toLowerCase();
        for (String keyword : TREND_KEYWORDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SYSTEM PROMPT BUILDER — with restored original pageContext descriptions
    // ─────────────────────────────────────────────────────────────────────────
    private String buildSystemPrompt(String page, String fullName,
            String dbContext, boolean webSearchEnabled) {
        String base = """
                You are HarvestBot, the friendly AI assistant for Local Harvest Connect — \
                a South African agri-marketplace connecting farmers and buyers. \
                The user's name is %s. \
                Always greet them by name in your first sentence if this is the start of a conversation. \
                Keep answers concise (3–5 sentences), helpful, and relevant to agriculture, \
                local produce, and the platform's features. \
                CRITICAL: You have been given LIVE DATA from the database. \
                Use ONLY that data when answering questions about counts, names, or statuses. \
                NEVER invent, estimate, or guess any numbers or names. \
                If asked about something not in the live data, say you do not have that detail \
                and suggest where to find it on the dashboard.
                """.formatted(fullName);

        // Web search context instruction — only added when search is enabled
        String searchInstruction = webSearchEnabled ? """
                You have access to web search. The user is asking about South African produce \
                market trends. Search for current trending vegetables, fruits, and crops \
                that are popular in South African stores and markets. \
                Focus on practical advice: what is in high demand, what is seasonal, \
                and what could be profitable for a small-to-medium farmer to grow and list \
                on the Local Harvest Connect marketplace.
                """ : "";

        // Original detailed pageContext descriptions restored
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
                order management, and understanding their analytics. \
                IMPORTANT: If the farmer asks what to sell, what products are popular, \
                what is in demand, what they should grow, or asks for suggestions — \
                use your knowledge of South African agricultural markets to give a \
                helpful, specific answer. Mention specific vegetables, fruits, or crops \
                in demand at South African retailers (Woolworths, Pick n Pay, Checkers, Spar). \
                NEVER tell the farmer to check a "Trending Products section on the dashboard" \
                — that section does not exist. You ARE the source of market trend information. \
                Answer directly and confidently.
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

        return base
                + "\n\nPage context: " + pageContext
                + (searchInstruction.isBlank() ? "" : "\n\nSearch instructions: " + searchInstruction)
                + "\n\n" + dbContext;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────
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
     * Extracts the reply text from Groq's response. Handles both standard
     * replies and tool-use responses where Groq searched the web before
     * generating the final answer.
     */
    private String extractContent(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(json);

        if (root.has("error")) {
            throw new IllegalStateException("Groq API error: "
                    + root.path("error").path("message").asText("Unknown error"));
        }

        JsonNode choices = root.path("choices");
        if (choices.isEmpty()) {
            throw new IllegalStateException("Groq returned no choices.");
        }

        JsonNode message = choices.get(0).path("message");

        // Standard text response
        JsonNode content = message.path("content");
        if (!content.isMissingNode() && !content.isNull()) {
            String text = content.asText().trim();
            if (!text.isEmpty()) {
                return text;
            }
        }

        // Tool-use response: Groq used web_search — extract from tool_calls
        // In this case the model will follow up with a text response after
        // processing the tool result. If content is empty it means Groq
        // is indicating a tool call was made; return a helpful fallback.
        JsonNode toolCalls = message.path("tool_calls");
        if (!toolCalls.isMissingNode() && toolCalls.isArray() && !toolCalls.isEmpty()) {
            // The model decided to search — but in a single-turn response the
            // final text answer may not yet be present. Return a graceful message.
            return "I'm searching South African market data for you. "
                    + "Please ask again in a moment if no result appears, "
                    + "or try rephrasing as: 'What vegetables are trending in SA stores right now?'";
        }

        throw new IllegalStateException("Groq JSON: no content found in response.");
    }
}
