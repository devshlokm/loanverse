package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.*;

import java.nio.file.*;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfigService {

    @Value("${app.config.path:}")
    private String externalConfigPath; // e.g., /var/loanverse/config/app-config.json

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CLASSPATH_DEFAULT = "config/app-config.json";

    /**
     * Load config:
     * 1) If external file exists (app.config.path), return it.
     * 2) Else, return classpath default (resources/config/app-config.json).
     * 3) If neither found, return {}.
     */
    public Map<String, Object> getConfig() {
        try {
            // 1) Try external override
            if (externalConfigPath != null && !externalConfigPath.isBlank()) {
                Path p = Paths.get(externalConfigPath);
                if (Files.exists(p)) {
                    try (InputStream is = Files.newInputStream(p)) {
                        return objectMapper.readValue(is, new TypeReference<Map<String, Object>>() {});
                    }
                }
            }

            // 2) Fallback to classpath default
            ClassPathResource cpr = new ClassPathResource(CLASSPATH_DEFAULT);
            if (cpr.exists()) {
                try (InputStream is = cpr.getInputStream()) {
                    return objectMapper.readValue(is, new TypeReference<Map<String, Object>>() {});
                }
            }

            // 3) Nothing found
            return Map.of();

        } catch (Exception e) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "Failed to read config");
        }
    }

    /**
     * Persist config:
     * Always write to the external path. If not set, create an in-project data directory.
     * This avoids attempting to write inside the packaged JAR.
     */
    public void updateConfig(Map<String, Object> cfg) {
        try {
            Path target;
            if (externalConfigPath != null && !externalConfigPath.isBlank()) {
                target = Paths.get(externalConfigPath);
            } else {
                // sensible default if not configured: ./data/app-config.json (relative to working dir)
                target = Paths.get("data", "app-config.json");
            }

            Files.createDirectories(target.getParent());

            // pretty-printed JSON, UTF-8
            byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(cfg);
            try (OutputStream os = Files.newOutputStream(target, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                os.write(json);
            }
        } catch (Exception e) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "Failed to write config");
        }
    }

    /**
     * Optional helper for optimistic concurrency support via client ETag (hash of current JSON).
     */
    public String currentEtag() {
        try {
            Map<String, Object> cfg = getConfig();
            JsonNode jsonNode = objectMapper.valueToTree(cfg);
            byte[] canonical = objectMapper.writeValueAsBytes(jsonNode);
            // simple weak ETag (hex of hash) – you can replace with stronger hash if needed
            int hash = java.util.Arrays.hashCode(canonical);
            return "W/\"" + Integer.toHexString(hash) + "\"";
        } catch (Exception e) {
            return "W/\"0\"";
        }
    }
}