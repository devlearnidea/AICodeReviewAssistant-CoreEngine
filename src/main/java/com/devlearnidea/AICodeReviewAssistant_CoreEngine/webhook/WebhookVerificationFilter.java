package com.devlearnidea.AICodeReviewAssistant_CoreEngine.webhook;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
@Slf4j
public class WebhookVerificationFilter {

    @Value("${github.webhook.secret}")
    private String webhookSecret;

    public boolean isValidSignature(String rawPayload, String signatureHeader) {
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            log.warn("Missing or malformed GitHub signature header");
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

            String expectedSignature = "sha256=" + HexFormat.of()
                    .formatHex(mac.doFinal(
                            rawPayload.getBytes(StandardCharsets.UTF_8)));

            // MessageDigest.isEqual = constant time comparison
            // Why not .equals()? — .equals() is vulnerable to timing attacks
            // Hackers can guess the secret by measuring how long comparison takes
            return MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    signatureHeader.getBytes(StandardCharsets.UTF_8));

        } catch (Exception e) {
            log.error("Signature verification error", e);
            return false;
        }
    }
}