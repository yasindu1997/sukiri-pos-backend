package lk.acpt.sukiri_pos.dto.response;

import java.time.LocalDateTime;

import lk.acpt.sukiri_pos.entity.enums.Role;

public record UserResponse(
        Long id,
        String fullName,
        String username,
        Role role,
        boolean active,
        boolean mustChangePassword,
        LocalDateTime createdAt) {
}
