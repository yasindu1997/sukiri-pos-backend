package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name must be at most 100 characters") String name,
        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^0\\d{9}$", message = "Phone must be 10 digits starting with 0") String phone,
        @Size(max = 200, message = "Address must be at most 200 characters") String address,
        boolean active) {
}
