package lk.acpt.sukiri_pos.dto.common;

import java.time.LocalDateTime;
import java.util.Map;

/** Uniform error body for every failed request (spec §5.7). */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors) {

    public static ErrorResponse of(int status, String error, String message, Map<String, String> fieldErrors) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message,
                fieldErrors == null ? Map.of() : fieldErrors);
    }
}
