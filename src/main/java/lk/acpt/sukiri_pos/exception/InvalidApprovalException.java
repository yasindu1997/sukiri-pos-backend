package lk.acpt.sukiri_pos.exception;

import org.springframework.http.HttpStatus;

public class InvalidApprovalException extends ApiException {

    public InvalidApprovalException(String message) {
        super(ErrorCode.APPROVAL_INVALID, HttpStatus.FORBIDDEN, message);
    }
}
