package com.aoying.feishubot.handler;

import com.aoying.feishubot.service.ClaudeService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lark.oapi.Client;
import com.lark.oapi.service.im.ImService;
import com.lark.oapi.service.im.v1.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventHandler extends ImService.P2MessageReceiveV1Handler {

    private final Client feishuApiClient;
    private final ClaudeService claudeService;
    private final ObjectMapper objectMapper;

    // Feishu may deliver the same event more than once; deduplicate by message ID.
    private final Set<String> seenMessageIds = Collections.synchronizedSet(
            Collections.newSetFromMap(new LinkedHashMap<>(128, 0.75f, false) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> e) {
                    return size() > 100;
                }
            }));

    @Override
    public void handle(P2MessageReceiveV1 event) throws Exception {
        P2MessageReceiveV1Data data = event.getEvent();
        EventMessage message = data.getMessage();
        EventSender sender  = data.getSender();

        if (!"text".equals(message.getMessageType())) {
            return;
        }

        if (!seenMessageIds.add(message.getMessageId())) {
            log.debug("Duplicate message ignored: {}", message.getMessageId());
            return;
        }

        String openId  = sender.getSenderId().getOpenId();
        String chatId  = message.getChatId();
        String rawText = extractText(message.getContent());

        if (rawText.isBlank()) return;

        if ("/reset".equalsIgnoreCase(rawText.trim())) {
            claudeService.resetConversation(openId);
            sendReply(chatId, "对话已重置，请继续提问！");
            return;
        }

        log.info("Message from openId={} chatId={}: {}", openId, chatId, rawText);

        String reply = claudeService.chat(openId, rawText);
        sendReply(chatId, reply);
    }

    private String extractText(String contentJson) {
        try {
            JsonNode node = objectMapper.readTree(contentJson);
            return node.path("text").asText("").trim();
        } catch (Exception e) {
            log.warn("Failed to parse message content: {}", contentJson);
            return "";
        }
    }

    private void sendReply(String chatId, String text) {
        try {
            String content = objectMapper.writeValueAsString(
                    java.util.Map.of("text", text));

            CreateMessageReq req = CreateMessageReq.newBuilder()
                    .receiveIdType("chat_id")
                    .createMessageReqBody(CreateMessageReqBody.newBuilder()
                            .receiveId(chatId)
                            .msgType("text")
                            .content(content)
                            .build())
                    .build();

            CreateMessageResp resp = feishuApiClient.im().message().create(req);
            if (resp.getCode() != 0) {
                log.error("Feishu sendMessage failed: code={} msg={}", resp.getCode(), resp.getMsg());
            }
        } catch (Exception e) {
            log.error("Failed to send reply to chatId={}", chatId, e);
        }
    }
}
