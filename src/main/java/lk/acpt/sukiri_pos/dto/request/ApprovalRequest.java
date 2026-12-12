package lk.acpt.sukiri_pos.dto.request;

/** Admin credentials entered in the approval dialog (spec §2). Validated by AdminApprovalService. */
public record ApprovalRequest(String username, String password) {
}
