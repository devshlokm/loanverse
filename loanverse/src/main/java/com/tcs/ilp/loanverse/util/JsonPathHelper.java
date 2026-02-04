package com.tcs.ilp.loanverse.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Helper to set a dot-separated path in a Jackson ObjectNode (creates parents if missing).
 */
public final class JsonPathHelper {

    private static final ObjectMapper OM = new ObjectMapper();

    private JsonPathHelper() {}

    /**
     * Set value at dot path (e.g. "documents.addressProof"). Creates parent objects as needed.
     */
    public static void setAtPath(ObjectNode root, String dotPath, String value) {
        if (root == null || dotPath == null || dotPath.isBlank()) return;
        String[] parts = dotPath.split("\\.");
        ObjectNode current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            String key = parts[i];
            JsonNode next = current.get(key);
            if (next == null || !next.isObject()) {
                ObjectNode newChild = OM.createObjectNode();
                current.set(key, newChild);
                current = newChild;
            } else {
                current = (ObjectNode) next;
            }
        }
        current.put(parts[parts.length - 1], value);
    }
}
