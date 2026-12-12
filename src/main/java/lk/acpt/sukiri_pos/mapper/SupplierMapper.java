package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import lk.acpt.sukiri_pos.dto.request.SupplierRequest;
import lk.acpt.sukiri_pos.dto.response.SupplierResponse;
import lk.acpt.sukiri_pos.entity.Supplier;

@Mapper
public interface SupplierMapper {

    SupplierResponse toResponse(Supplier supplier);

    @Mapping(target = "id", ignore = true)
    Supplier toEntity(SupplierRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntity(SupplierRequest request, @MappingTarget Supplier supplier);
}
