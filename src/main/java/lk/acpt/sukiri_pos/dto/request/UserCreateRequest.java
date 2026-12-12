package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lk.acpt.sukiri_pos.entity.enums.Role;

public record UserCreateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must be at most 100 characters") String fullName,
        @NotBlank(message = "Username is required")
        @Pattern(regexp = "^[a-zA-Z0-9._-]{3,50}$",
                message = "Username must be 3 to 50 letters, numbers, dots, dashes or underscores") String username,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 64, message = "Password must be 6 to 64 characters") String password,
        @NotNull(message = "Role is required") Role role) {
}
