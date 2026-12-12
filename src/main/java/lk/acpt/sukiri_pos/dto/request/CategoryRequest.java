package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "Name is required") @Size(max = 50, message = "Name must be at most 50 characters") String name,
        @Min(value = 0, message = "Display order cannot be negative") int displayOrder,
        boolean active) {
}
