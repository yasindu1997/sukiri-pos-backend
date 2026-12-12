package lk.acpt.sukiri_pos.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/** A business rule was broken by otherwise well-formed input. Optionally carries field errors. */
@Getter
public class BusinessValidationException extends ApiException {

    private final Map<String, String> fieldErrors;

    public BusinessValidationException(String message) {
        this(message, Map.of());
    }

    public BusinessValidationException(String message, Map<String, String> fieldErrors) {
        super(ErrorCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST, message);
        this.fieldErrors = fieldErrors;
    }

    public static BusinessValidationException field(String field, String message) {
        return new BusinessValidationException(message, Map.of(field, message));
    }
}
