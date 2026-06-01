package com.aoying.feishubot.service;

import com.aoying.feishubot.config.ClaudeProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaudeService {

    private final RestClient restClient;
    private final ClaudeProperties props;
    private final ConversationService conversationService;

    /**
     * Send the user's message to Claude, including full conversation history,
     * and return Claude's reply text.
     */
    public String chat(String openId, String userText) {
        conversationService.append(openId, "user", userText);

        ClaudeRequest request = new ClaudeRequest(
                props.getModel(),
                props.getMaxTokens(),
                props.getSystemPrompt(),
                conversationService.getHistory(openId)
        );

        try {
            ClaudeResponse response = restClient.post()
                    .uri(props.getApiUrl())
                    .header("x-api-key", props.getApiKey())
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json; charset=UTF-8")
                    .body(request)
                    .retrieve()
                    .body(ClaudeResponse.class);

            String reply = extractText(response);
            conversationService.append(openId, "assistant", reply);
            return reply;

        } catch (Exception e) {
            log.error("Claude API call failed for openId={}", openId, e);
            // Remove the user message we already appended so history stays clean
            List<Map<String, String>> history = new java.util.ArrayList<>(
                    conversationService.getHistory(openId));
            if (!history.isEmpty()) {
                conversationService.clear(openId);
                history.remove(history.size() - 1);
                history.forEach(m -> conversationService.append(openId, m.get("role"), m.get("content")));
            }
            return "抱歉，AI 服务暂时不可用，请稍后再试。";
        }
    }

    private String extractText(ClaudeResponse response) {
        if (response == null || response.content() == null || response.content().isEmpty()) {
            return "（无回复）";
        }
        return response.content().stream()
                .filter(c -> "text".equals(c.type()))
                .map(ContentBlock::text)
                .findFirst()
                .orElse("（无回复）");
    }

    public void resetConversation(String openId) {
        conversationService.clear(openId);
    }

    // ── DTOs ────────────────────────────────────────────────────────────────

    record ClaudeRequest(
            String model,
            @JsonProperty("max_tokens") int maxTokens,
            String system,
            List<Map<String, String>> messages
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ClaudeResponse(List<ContentBlock> content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ContentBlock(String type, String text) {}
}
