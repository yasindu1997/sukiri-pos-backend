package lk.acpt.sukiri_pos.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code app.jwt.*}: HS256 secret (Base64, at least 256 bits) and token lifetime. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMs) {
}
