package lk.acpt.sukiri_pos.exception;

import org.springframework.http.HttpStatus;

public class ApprovalRequiredException extends ApiException {

    public ApprovalRequiredException(String message) {
        super(ErrorCode.APPROVAL_REQUIRED, HttpStatus.FORBIDDEN, message);
    }
}
