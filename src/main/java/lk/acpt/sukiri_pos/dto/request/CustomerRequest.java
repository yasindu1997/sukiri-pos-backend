package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^0\\d{9}$", message = "Phone must be 10 digits starting with 0") String phone,
        @Size(max = 255, message = "Address must be at most 255 characters") String address,
        @Email(message = "Enter a valid email address") @Size(max = 100) String email,
        @Size(max = 500, message = "Notes must be at most 500 characters") String notes,
        Boolean active) {
}
