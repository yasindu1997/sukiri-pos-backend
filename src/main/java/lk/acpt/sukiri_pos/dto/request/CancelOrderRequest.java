package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cancel (open order) or void (paid order). returnStock=false records prepared food as wastage. */
public record CancelOrderRequest(
        @NotBlank(message = "A reason is required") @Size(max = 255, message = "Reason must be at most 255 characters") String reason,
        boolean returnStock,
        ApprovalRequest approval) {
}
