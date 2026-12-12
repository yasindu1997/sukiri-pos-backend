package lk.acpt.sukiri_pos.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/** Base class for every business exception. The global handler turns it into an ErrorResponse. */
@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus status;

    protected ApiException(ErrorCode errorCode, HttpStatus status, String message) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }
}
