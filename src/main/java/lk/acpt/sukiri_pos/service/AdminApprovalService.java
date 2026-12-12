package lk.acpt.sukiri_pos.service;

import lk.acpt.sukiri_pos.dto.request.ApprovalRequest;
import lk.acpt.sukiri_pos.entity.User;

/** Verifies admin approval for restricted cashier actions (spec §2). */
public interface AdminApprovalService {

    /**
     * @param approval admin credentials from the request (may be null)
     * @param action   short description used in error messages, e.g. "cancel this order"
     * @return the approving admin (the caller itself when the caller is an admin)
     */
    User requireApproval(ApprovalRequest approval, String action);
}
