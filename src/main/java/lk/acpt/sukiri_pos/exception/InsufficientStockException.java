package lk.acpt.sukiri_pos.exception;

import org.springframework.http.HttpStatus;

public class InsufficientStockException extends ApiException {

    public InsufficientStockException(String message) {
        super(ErrorCode.INSUFFICIENT_STOCK, HttpStatus.CONFLICT, message);
    }
}
