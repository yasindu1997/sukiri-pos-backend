package lk.acpt.sukiri_pos.dto.response;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String phone,
        String address,
        String email,
        String notes,
        boolean active,
        LocalDateTime createdAt) {
}
