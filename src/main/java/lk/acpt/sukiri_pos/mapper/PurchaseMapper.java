package lk.acpt.sukiri_pos.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import lk.acpt.sukiri_pos.dto.response.PurchaseResponse;
import lk.acpt.sukiri_pos.entity.Purchase;
import lk.acpt.sukiri_pos.entity.PurchaseLine;

@Mapper
public interface PurchaseMapper {

    @Mapping(target = "supplierId", source = "supplier.id")
    @Mapping(target = "supplierName", source = "supplier.name")
    @Mapping(target = "createdByName", source = "createdBy.fullName")
    @Mapping(target = "lines", source = "lines")
    PurchaseResponse toResponse(Purchase purchase);

    /** List view without lines (avoids loading them). */
    default PurchaseResponse toSummary(Purchase p) {
        return new PurchaseResponse(p.getId(), p.getSupplier().getId(), p.getSupplier().getName(),
                p.getPurchaseDate(), p.getInvoiceNo(), p.getTotalAmount(), p.getCreatedBy().getFullName(),
                p.getCreatedAt(), List.of());
    }

    @Mapping(target = "ingredientId", source = "ingredient.id")
    @Mapping(target = "ingredientName", source = "ingredient.name")
    @Mapping(target = "unit", source = "ingredient.unit")
    PurchaseResponse.Line toLine(PurchaseLine line);
}
