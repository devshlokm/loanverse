



package com.tcs.ilp.loanverse.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Slf4j
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final String secret;
    private final ObjectMapper mapper = new ObjectMapper();

    public JwtAuthFilter(@org.springframework.beans.factory.annotation.Value("${app.security.jwt.secret}") String secret) {
        this.secret = secret;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String auth = req.getHeader(HttpHeaders.AUTHORIZATION);
        log.info("Auth {}", auth);
        if (auth != null && auth.startsWith("Bearer ")) {

            String token = auth.substring(7);
            log.info("token {}", token);
            try {
                Map<String, Object> claims = verifyAndDecode(token); // throws on invalid

                // Basic expiry check
                Object expObj = claims.get("exp");
                if (expObj instanceof Number exp && Instant.now().getEpochSecond() > exp.longValue()) {
                    throw new RuntimeException("JWT expired");
                }

                // Extract subject and role
                String sub = String.valueOf(claims.get("sub")); // userId as string
                String role = String.valueOf(claims.get("role")); // e.g., customer/admin/management/loan_officer/field_officer
                log.info("sub {} role {}", sub, role);

                // Map to Spring authority (ROLE_*)
                String springRole = "ROLE_" + role.toUpperCase();
                var authToken = new UsernamePasswordAuthenticationToken(
                        sub, // principal = userId as string
                        null,
                        List.of(new SimpleGrantedAuthority(springRole))
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception e) {
                // invalid token → proceed unauthenticated (endpoint rules will block)
                log.info("{}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(req, res);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> verifyAndDecode(String jwt) throws Exception {
        String[] parts = jwt.split("\\.");
        if (parts.length != 3) throw new IllegalArgumentException("Malformed JWT");

        String header = parts[0];
        String payload = parts[1];
        String signature = parts[2];

        String data = header + "." + payload;
        String expectedSig = base64Url(hmacSha256(data, secret));
        if (!expectedSig.equals(signature)) throw new SecurityException("Invalid signature");

        byte[] json = Base64.getUrlDecoder().decode(payload);
        return mapper.readValue(json, Map.class);
    }

    private static byte[] hmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
