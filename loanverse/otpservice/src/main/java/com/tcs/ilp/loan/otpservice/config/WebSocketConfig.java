package com.tcs.ilp.loan.otpservice.config;

import com.tcs.ilp.loan.otpservice.ws.ClientIdHandshakeInterceptor;
import com.tcs.ilp.loan.otpservice.ws.OtpWebSocketHandler;
//import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ObjectMapper objectMapper;

    public WebSocketConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(otpWebSocketHandler(), "/ws")
                .addInterceptors(new ClientIdHandshakeInterceptor())
                .setAllowedOrigins("*"); // open for dev; restrict in prod if needed
    }

    @Bean
    public OtpWebSocketHandler otpWebSocketHandler() {
        return new OtpWebSocketHandler(objectMapper);
    }
}