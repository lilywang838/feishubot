package com.aoying.feishubot.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory multi-turn conversation history, keyed by Feishu open_id.
 * Each entry is a list of {role, content} maps ready to send to Claude.
 *
 * Replace with Redis / DB persistence for production.
 */
@Service
public class ConversationService {

    private static final int MAX_HISTORY_TURNS = 20;

    private final Map<String, List<Map<String, String>>> store = new ConcurrentHashMap<>();

    public List<Map<String, String>> getHistory(String openId) {
        return Collections.unmodifiableList(
                store.computeIfAbsent(openId, k -> new ArrayList<>()));
    }

    public void append(String openId, String role, String content) {
        List<Map<String, String>> history =
                store.computeIfAbsent(openId, k -> new ArrayList<>());
        history.add(Map.of("role", role, "content", content));

        // Keep the sliding window — always drop oldest user+assistant pair
        while (history.size() > MAX_HISTORY_TURNS * 2) {
            history.remove(0);
            history.remove(0);
        }
    }

    public void clear(String openId) {
        store.remove(openId);
    }
}
