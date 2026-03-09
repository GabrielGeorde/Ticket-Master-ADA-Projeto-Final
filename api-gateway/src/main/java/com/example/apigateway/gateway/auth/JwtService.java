package com.example.apigateway.gateway.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class JwtService {

    private static final String HMAC_SHA_256 = "HmacSHA256";
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {
    };

    private final ObjectMapper objectMapper;
    private final String issuer;
    private final String secret;
    private final long expirationSeconds;

    public JwtService(
            ObjectMapper objectMapper,
            @Value("${security.jwt.issuer:eventmaster-gateway}") String issuer,
            @Value("${security.jwt.secret:eventmaster-super-secret-change-me}") String secret,
            @Value("${security.jwt.expiration-seconds:3600}") long expirationSeconds) {
        this.objectMapper = objectMapper;
        this.issuer = issuer;
        this.secret = secret;
        this.expirationSeconds = expirationSeconds;
    }

    public LoginResponse issueToken(AuthService.UserIdentity user) {
        try {
            long now = Instant.now().getEpochSecond();
            long exp = now + expirationSeconds;

            Map<String, Object> header = Map.of(
                    "alg", "HS256",
                    "typ", "JWT"
            );

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", user.username());
            payload.put("scope", user.scope());
            payload.put("iss", issuer);
            payload.put("iat", now);
            payload.put("exp", exp);

            String encodedHeader = encodeJson(header);
            String encodedPayload = encodeJson(payload);
            String signature = sign(encodedHeader + "." + encodedPayload);

            String token = encodedHeader + "." + encodedPayload + "." + signature;
            return new LoginResponse(token, "Bearer", expirationSeconds, user.scope());
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao gerar token JWT", ex);
        }
    }

    public Optional<JwtPrincipal> validateToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return Optional.empty();
            }

            String signedContent = parts[0] + "." + parts[1];
            String expectedSignature = sign(signedContent);
            if (!MessageDigest.isEqual(parts[2].getBytes(StandardCharsets.UTF_8), expectedSignature.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            Map<String, Object> payload = objectMapper.readValue(payloadBytes, MAP_TYPE);

            String sub = asString(payload.get("sub"));
            String scope = asString(payload.get("scope"));
            String tokenIssuer = asString(payload.get("iss"));
            long exp = asLong(payload.get("exp"));

            if (sub == null || scope == null || tokenIssuer == null) {
                return Optional.empty();
            }

            if (!issuer.equals(tokenIssuer)) {
                return Optional.empty();
            }

            long now = Instant.now().getEpochSecond();
            if (exp < now) {
                return Optional.empty();
            }

            return Optional.of(new JwtPrincipal(sub, scope));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String encodeJson(Map<String, Object> source) throws Exception {
        byte[] json = objectMapper.writeValueAsBytes(source);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json);
    }

    private String sign(String content) throws Exception {
        Mac mac = Mac.getInstance(HMAC_SHA_256);
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA_256);
        mac.init(key);
        byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
    }

    private String asString(Object value) {
        if (value == null) {
            return null;
        }
        return String.valueOf(value);
    }

    private long asLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text) {
            return Long.parseLong(text);
        }
        throw new IllegalArgumentException("Valor numerico invalido");
    }

    public record JwtPrincipal(String subject, String scope) {
    }
}
