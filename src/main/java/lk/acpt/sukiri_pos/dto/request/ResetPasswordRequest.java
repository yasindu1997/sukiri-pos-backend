package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "New password is required")
        @Size(min = 6, max = 64, message = "Password must be 6 to 64 characters") String newPassword) {
}
