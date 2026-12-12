package lk.acpt.sukiri_pos.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Compact menu for the order screen: active categories → items → sizes with availability. */
public record PosMenuResponse(List<Category> categories) {

    public record Category(Long id, String name, List<Item> items) {
    }

    public record Item(Long id, String name, String description, String imageUrl, List<Size> sizes) {
    }

    public record Size(Long id, String name, BigDecimal price, boolean available, String unavailableReason) {
    }
}
