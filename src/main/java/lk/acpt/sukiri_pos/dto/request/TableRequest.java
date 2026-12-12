package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TableRequest(
        @NotBlank(message = "Table number is required")
        @Size(max = 20, message = "Table number must be at most 20 characters") String tableNo,
        @Min(value = 1, message = "Seats must be at least 1") @Max(value = 50, message = "Seats must be at most 50") int seats,
        boolean active) {
}
