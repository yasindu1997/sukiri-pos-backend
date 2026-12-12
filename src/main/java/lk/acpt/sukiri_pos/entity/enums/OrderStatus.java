package lk.acpt.sukiri_pos.entity.enums;

/** OPEN → PAID → (VOIDED), or OPEN → CANCELLED (spec §3.6.2). */
public enum OrderStatus {
    OPEN,
    PAID,
    CANCELLED,
    VOIDED
}
