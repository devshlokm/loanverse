package com.tcs.ilp.loan.otpservice.ws;

//import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

public class OtpWebSocketHandler extends TextWebSocketHandler {

    // id -> sessions
    private final ConcurrentHashMap<String, CopyOnWriteArraySet<WebSocketSession>> registry = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public OtpWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        String id = (String) session.getAttributes().get("clientId");
        registry.computeIfAbsent(id, k -> new CopyOnWriteArraySet<>()).add(session);
    }

    @Override
    public void handleTransportError(@NonNull WebSocketSession session, @NonNull Throwable exception) throws Exception {
        cleanup(session);
        session.close(CloseStatus.SERVER_ERROR);
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        cleanup(session);
    }

    private void cleanup(WebSocketSession session) {
        String id = (String) session.getAttributes().get("clientId");
        if (id != null) {
            Set<WebSocketSession> set = registry.get(id);
            if (set != null) {
                set.remove(session);
                if (set.isEmpty()) registry.remove(id);
            }
        }
    }

    public boolean sendOtpTo(String id, String otp) {
        Set<WebSocketSession> sessions = registry.get(id);
        if (sessions == null || sessions.isEmpty()) return false;

        OtpPushMessage payload = new OtpPushMessage("OTP", otp, Instant.now().toString());
        TextMessage text;
        try {
            text = new TextMessage(objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            return false;
        }

        sessions.forEach(s -> {
            if (s.isOpen()) {
                try {
                    s.sendMessage(text);
                } catch (IOException ignored) { }
            }
        });
        return true;
    }

    // Simple payload
    public record OtpPushMessage(String type, String otp, String ts) {}
}