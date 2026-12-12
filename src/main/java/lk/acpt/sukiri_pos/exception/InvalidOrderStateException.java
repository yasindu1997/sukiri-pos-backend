package lk.acpt.sukiri_pos.exception;

import org.springframework.http.HttpStatus;

public class InvalidOrderStateException extends ApiException {

    public InvalidOrderStateException(String message) {
        super(ErrorCode.INVALID_STATE, HttpStatus.CONFLICT, message);
    }
}
