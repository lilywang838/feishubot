package com.aoying.feishubot.runner;

import com.aoying.feishubot.config.FeishuProperties;
import com.aoying.feishubot.handler.MessageEventHandler;
import com.lark.oapi.event.EventDispatcher;
import com.lark.oapi.ws.Client;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FeishuWsRunner implements ApplicationRunner {

    private final FeishuProperties feishuProperties;
    private final MessageEventHandler messageEventHandler;

    @Override
    public void run(ApplicationArguments args) {
        EventDispatcher dispatcher = EventDispatcher.newBuilder("", "")
                .onP2MessageReceiveV1(messageEventHandler)
                .build();

        Client wsClient = new Client.Builder(
                feishuProperties.getAppId(),
                feishuProperties.getAppSecret())
                .eventHandler(dispatcher)
                .autoReconnect(true)
                .build();

        Thread wsThread = new Thread(() -> {
            try {
                log.info("Starting Feishu WebSocket long connection...");
                wsClient.start();
            } catch (Exception e) {
                log.error("Feishu WebSocket connection error", e);
            }
        }, "feishu-ws");
        wsThread.setDaemon(true);
        wsThread.start();

        log.info("Feishu bot started in WebSocket (pool) mode.");
    }
}
