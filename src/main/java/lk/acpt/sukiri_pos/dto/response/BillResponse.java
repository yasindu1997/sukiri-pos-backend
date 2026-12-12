package lk.acpt.sukiri_pos.dto.response;

/** Everything the 80mm bill needs: hotel details + the order. {@code copy} marks reprints (FR-8.4). */
public record BillResponse(SettingsResponse hotel, OrderResponse order, boolean copy) {
}
