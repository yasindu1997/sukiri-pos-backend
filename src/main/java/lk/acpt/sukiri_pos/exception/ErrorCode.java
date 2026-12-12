package lk.acpt.sukiri_pos.exception;

/** Machine-readable error codes returned in {@code ErrorResponse.error} (spec §5.7). */
public enum ErrorCode {
    VALIDATION_FAILED,
    MALFORMED_REQUEST,
    UNAUTHORIZED,
    FORBIDDEN,
    APPROVAL_REQUIRED,
    APPROVAL_INVALID,
    NOT_FOUND,
    DUPLICATE_RESOURCE,
    INSUFFICIENT_STOCK,
    INVALID_STATE,
    CONCURRENT_UPDATE,
    INTERNAL_ERROR
}
