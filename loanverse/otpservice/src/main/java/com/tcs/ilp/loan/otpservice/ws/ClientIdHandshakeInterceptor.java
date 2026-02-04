package com.tcs.ilp.loan.otpservice.ws;

import com.tcs.ilp.loan.otpservice.util.IdentifierUtil;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.net.URI;
import java.util.Map;

public class ClientIdHandshakeInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(@NonNull ServerHttpRequest request,
                                   @NonNull ServerHttpResponse response,
                                   @NonNull WebSocketHandler wsHandler,
                                   @NonNull Map<String, Object> attributes) {
        URI uri = request.getURI();
        String query = uri.getQuery(); // e.g., id=+911234567890
        String id = null;
        if (query != null) {
            for (String kv : query.split("&")) {
                String[] parts = kv.split("=", 2);
                if (parts.length == 2 && parts[0].equals("id")) {
                    id = parts[1];
                    break;
                }
            }
        }
        if (id == null || !IdentifierUtil.isValidRecipient(id)) {
            return false; // reject if id missing or invalid
        }
        attributes.put("clientId", id);
        return true;
    }

    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request,
                               @NonNull ServerHttpResponse response,
                               @NonNull WebSocketHandler wsHandler,
                               Exception exception) { }
}