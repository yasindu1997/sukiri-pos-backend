package lk.acpt.sukiri_pos.dto.response;

public record LoginResponse(String token, long expiresInMs, UserResponse user) {
}
