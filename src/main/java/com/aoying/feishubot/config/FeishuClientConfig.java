package com.aoying.feishubot.config;

import com.fasterxml.jackson.core.json.JsonWriteFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.lark.oapi.Client;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class FeishuClientConfig {

    @Bean
    public Client feishuApiClient(FeishuProperties props) {
        return Client.newBuilder(props.getAppId(), props.getAppSecret()).build();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
                .enable(JsonWriteFeature.ESCAPE_NON_ASCII)
                .build();
    }

    @Bean
    public RestClient restClient() {
        return RestClient.builder().build();
    }
}
