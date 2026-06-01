# feishubot — Project Guide

## What This Is
A Feishu (Lark) IM bot that relays user messages to Claude and sends replies back.
It connects to Feishu via a **WebSocket long connection** (no inbound HTTP webhook needed).

## Tech Stack
- Spring Boot 4.0.6 · Java 21
- Feishu/Lark Open Platform SDK (`oapi-sdk` 2.2.8) — WebSocket mode
- Spring `RestClient` — calls the Anthropic Claude Messages API directly
- Lombok · No database · No Thymeleaf

## Package Structure
```
com.aoying.feishubot
├── FeishuBotApplication.java          Entry point (@ConfigurationPropertiesScan)
├── config/
│   ├── FeishuProperties.java          Binds feishu.app-id / feishu.app-secret
│   ├── ClaudeProperties.java          Binds claude.api-key / api-url / model / max-tokens / system-prompt
│   └── FeishuClientConfig.java        Produces @Bean Client (Feishu REST) and @Bean RestClient (Claude)
├── runner/
│   └── FeishuWsRunner.java            ApplicationRunner — starts Feishu WS thread on startup
├── handler/
│   └── MessageEventHandler.java       Receives P2MessageReceiveV1, routes to ClaudeService
└── service/
    ├── ClaudeService.java             Calls Claude API; owns ClaudeRequest/Response records
    └── ConversationService.java       In-memory per-user history (ConcurrentHashMap, 20-turn window)
```

## Key Behaviors
- Only `text` message type is handled; all others are silently dropped.
- `/reset` command clears a user's conversation history.
- Conversation history is **in-memory only** — lost on restart. Comment in `ConversationService` says "Replace with Redis / DB for production."
- History window: `MAX_HISTORY_TURNS = 20` (40 messages max per user).
- On Claude API error the last user message is rolled back from history.

## Configuration (`application.properties`)
| Key | Purpose |
|-----|---------|
| `feishu.app-id` | Feishu app credential |
| `feishu.app-secret` | Feishu app credential |
| `claude.api-key` | Anthropic API key |
| `claude.api-url` | `https://api.anthropic.com/v1/messages` |
| `claude.model` | e.g. `claude-sonnet-4-6` |
| `claude.max-tokens` | Response token limit |
| `claude.system-prompt` | System persona sent on every request |

## Build & Run
```
./mvnw spring-boot:run
```
No database setup required. The bot connects to Feishu immediately on startup.

## Secrets Warning
`application.properties` currently contains live credentials (app secret, API key) in plain text.
Do **not** commit this file to a public repo. Use environment variable overrides or a secrets manager.
