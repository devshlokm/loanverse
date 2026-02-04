

package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.auth.CaptchaResponse;

import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CaptchaService {

    static class Entry {
        String value;
        Instant expiresAt;
    }

    private final Map<String, Entry> store = new ConcurrentHashMap<>();
    private final Duration ttl = Duration.ofMinutes(5);
    private static final String CAPTCHA_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Generate a CAPTCHA for a given session. Stores the server-side value and
     * returns a Base64 PNG image (without data: prefix).
     */
    public CaptchaResponse generate(String req) {

        String value = randomAlnum(6);
        Entry e = new Entry();
        e.value = value;
        e.expiresAt = Instant.now().plus(ttl);
        store.put(req, e);
        log.info("Captcha: {}", value);

        // Render CAPTCHA PNG and return Base64
        String imageBase64 = renderCaptchaToBase64Png(value);
        return CaptchaResponse.builder()
                .captchaId(req)
                .imageBase64(imageBase64) // raw Base64 PNG bytes (frontend can prepend data:image/png;base64,)
                .build();
    }

    /**
     * Verify and consume a CAPTCHA.
     */
    public void verify(String sessionId, String input) {
        if (sessionId == null || sessionId.isBlank() || input == null) {
            throw new ApiException(ErrorCode.INVALID_CAPTCHA, "Invalid captcha");
        }
        Entry e = store.get(sessionId);
        try {
            if (e == null) {
                throw new ApiException(ErrorCode.INVALID_CAPTCHA, "Invalid captcha");
            }
            if (Instant.now().isAfter(e.expiresAt)) {
                throw new ApiException(ErrorCode.INVALID_CAPTCHA, "Captcha expired");
            }
            if (!constantTimeEqualsIgnoreCase(e.value, input)) {
                throw new ApiException(ErrorCode.INVALID_CAPTCHA, "Invalid captcha");
            }
        } finally {
            // Remove regardless to enforce one-time use (adjust if you want retries)
            store.remove(sessionId);
        }
    }

    // ---------- Helpers ----------

    private static String randomAlnum(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(CAPTCHA_CHARS.charAt(SECURE_RANDOM.nextInt(CAPTCHA_CHARS.length())));
        }
        return sb.toString();
    }

    private static boolean constantTimeEqualsIgnoreCase(String a, String b) {
        if (a == null || b == null) return false;
        if (a.length() != b.length()) return false;
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            // compare upper-cased chars to avoid locale issues
            char ca = Character.toUpperCase(a.charAt(i));
            char cb = Character.toUpperCase(b.charAt(i));
            result |= (ca ^ cb);
        }
        return result == 0;
    }

    private static String renderCaptchaToBase64Png(String text) {
        // Configurable image settings
        final int width = 180;
        final int height = 64;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            // Background
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            // Graphics quality
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Light grid/noise background
            g.setColor(new Color(230, 230, 230));
            for (int i = 0; i < 12; i++) {
                int x1 = SECURE_RANDOM.nextInt(width);
                int y1 = SECURE_RANDOM.nextInt(height);
                int x2 = SECURE_RANDOM.nextInt(width);
                int y2 = SECURE_RANDOM.nextInt(height);
                g.drawLine(x1, y1, x2, y2);
            }

            // Text
            g.setColor(Color.BLACK);
            Font baseFont = new Font("SansSerif", Font.BOLD, 34);
            g.setFont(baseFont);
            FontMetrics fm = g.getFontMetrics();

            // compute start x centered
            int textWidth = fm.stringWidth(text);
            int startX = Math.max(8, (width - textWidth) / 2);
            int baselineY = (height + fm.getAscent() - fm.getDescent()) / 2;

            int x = startX;
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);

                // small random per-character transform
                double angle = Math.toRadians((SECURE_RANDOM.nextDouble() - 0.5) * 24); // -12..+12 deg
                int jitterY = SECURE_RANDOM.nextInt(7) - 3; // -3..+3 px
                int charW = fm.charWidth(ch);

                Graphics2D g2 = (Graphics2D) g.create();
                g2.rotate(angle, x + charW / 2.0, baselineY);
                g2.drawString(String.valueOf(ch), x, baselineY + jitterY);
                g2.dispose();

                x += charW + 2;
            }

            // Foreground noise (dots)
            for (int i = 0; i < 220; i++) {
                int nx = SECURE_RANDOM.nextInt(width);
                int ny = SECURE_RANDOM.nextInt(height);
                int shade = 120 + SECURE_RANDOM.nextInt(100);
                g.setColor(new Color(shade, shade, shade));
                g.fillRect(nx, ny, 1, 1);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", baos);
            byte[] png = baos.toByteArray();
            return Base64.getEncoder().encodeToString(png);
        } catch (Exception ex) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "Failed to render captcha image");
        }
    }
}
