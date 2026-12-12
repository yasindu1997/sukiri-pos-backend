package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.Role;

public record UserUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters") String fullName,
        @NotNull(message = "Role is required") Role role,
        boolean active) {
}
