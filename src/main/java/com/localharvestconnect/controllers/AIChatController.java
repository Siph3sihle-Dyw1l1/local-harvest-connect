package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.AIChatContextService;
import com.localharvestconnect.services.UserService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

/**
 * AIChatController — uses Spring AI ChatClient (same approach as SGSA). No
 * manual HTTP, no JSON building, no token size issues.
 *
 * @author S DYWILI
 */
@RestController
@RequestMapping("/api/chat")
public class AIChatController {

    private final UserService userService;
    private final AIChatContextService aiChatContextService;
    private final ChatClient chatClient;

    private static final String[] TREND_KEYWORDS = {
        "trending", "popular", "demand", "best crop",
        "what should i grow", "what should i sell", "what to grow",
        "what to sell", "most bought", "high demand", "in season",
        "market trend", "profitable crop", "best vegetable", "best fruit",
        "suggest", "recommend", "what can i sell", "what can i grow",
        "what products", "which products", "which crop",
        "which vegetable", "which fruit", "on demand", "what to plant",
        "what should i plant", "good crop", "best produce", "what sells",
        "profitable", "good money", "make money", "earn more",
        "increase income", "boost sales", "in demand",
        "popular crop", "popular produce", "hot product",
        "what is selling", "what's selling"
    };

    public AIChatController(UserService userService,
            AIChatContextService aiChatContextService,
            ChatClient.Builder chatClientBuilder) {
        this.userService = userService;
        this.aiChatContextService = aiChatContextService;
        this.chatClient = chatClientBuilder.build();
    }

    @PostMapping
    public ResponseEntity<?> chat(
            @RequestBody Map<String, String> body,
            Authentication auth) {

        Map<String, String> req = body != null ? body : Collections.emptyMap();
        String userMessage = req.getOrDefault("message", "").trim();
        String page = req.getOrDefault("page", "general").trim();

        if (userMessage.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Message cannot be empty."));
        }

        // Resolve logged-in user
        String username = (auth != null && auth.getName() != null) ? auth.getName() : "User";
        User currentUser = userService.findByUsername(username);
        String fullName = (currentUser != null) ? currentUser.getFullName() : username;
        User.Role role = (currentUser != null) ? currentUser.getRole() : null;

        boolean isTrend = role == User.Role.FARMER && isTrendQuery(userMessage);

        // Build system prompt with compact DB context
        String dbContext = aiChatContextService.buildContext(currentUser);
        String systemPrompt = buildSystemPrompt(page, fullName, dbContext, isTrend);

        try {
            String reply = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userMessage)
                    .call()
                    .content();

            return ResponseEntity.ok(Map.of("reply", reply));

        } catch (Exception e) {
            System.err.println("AI ERROR: " + e.getMessage());
            return ResponseEntity.status(500)
                    .body(Map.of("reply", "AI connection failed. Please try again."));
        }
    }

    // -------------------------------------------------------------------------
    // TREND DETECTION
    // -------------------------------------------------------------------------
    private boolean isTrendQuery(String message) {
        String lower = message.toLowerCase();
        for (String keyword : TREND_KEYWORDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // SYSTEM PROMPT
    // -------------------------------------------------------------------------
    private String buildSystemPrompt(String page, String fullName,
            String dbContext, boolean isTrend) {

        String base = """
                You are HarvestBot, the AI assistant for Local Harvest Connect — \
                a South African agri-marketplace connecting farmers and buyers. \
                The user's name is %s. \
                Be concise, helpful, and professional. \
                You can answer any question — general knowledge, maths, advice, \
                or anything platform-related. \
                When asked about platform data, use only the live data provided below. \
                Do not invent numbers or names.
                """.formatted(fullName);

        String trendInstruction = isTrend ? """
                The user is asking about current South African produce market trends. \
                Draw on your knowledge of what vegetables, fruits, and crops are in demand \
                at South African retailers (Woolworths, Pick n Pay, Checkers, Spar). \
                Give specific, practical advice: what is seasonal, what sells well, \
                and what would be profitable to list on the marketplace.
                """ : "";

        String pageContext = switch (page.toLowerCase()) {
            case "admin" ->
                """
                    The user is on the Admin dashboard. \
                    They manage farmer verifications, view management reports, \
                    and monitor all platform orders.
                    """;
            case "farmer" ->
                """
                    The user is on the Farmer dashboard. \
                    They manage produce listings, view incoming buyer orders, \
                    approve or reject orders, and track analytics. \
                    Assist with pricing, listing strategy, order management, and analytics.
                    """;
            case "marketplace" ->
                """
                    The user is on the Marketplace (buyer) page. \
                    They browse listings, filter by category or price, \
                    add items to their cart, and place orders.
                    """;
            default ->
                "The user is navigating the Local Harvest Connect platform.";
        };

        StringBuilder prompt = new StringBuilder();
        prompt.append(base);
        prompt.append("\n\nPage context: ").append(pageContext);
        if (!trendInstruction.isBlank()) {
            prompt.append("\n\nMarket trend guidance: ").append(trendInstruction);
        }
        if (!dbContext.isBlank()) {
            prompt.append("\n\n").append(dbContext);
        }
        return prompt.toString();
    }
}
