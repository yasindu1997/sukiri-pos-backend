package lk.acpt.sukiri_pos.dto.request;

import jakarta.validation.constraints.Size;

/**
 * Needed only for lines already sent to the kitchen: reason + admin approval.
 * {@code recordAsWastage}: the food was already prepared, so stock is not returned.
 */
public record RemoveOrderItemRequest(
        @Size(max = 255, message = "Reason must be at most 255 characters") String reason,
        boolean recordAsWastage,
        ApprovalRequest approval) {
}
