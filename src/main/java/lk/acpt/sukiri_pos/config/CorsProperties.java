package lk.acpt.sukiri_pos.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code app.cors.allowed-origins}: comma-separated frontend origins allowed to call the API. */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
