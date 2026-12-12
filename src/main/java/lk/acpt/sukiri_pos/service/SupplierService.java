package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.SupplierRequest;
import lk.acpt.sukiri_pos.dto.response.SupplierResponse;

public interface SupplierService {

    List<SupplierResponse> findAll(boolean activeOnly);

    SupplierResponse create(SupplierRequest request);

    SupplierResponse update(Long id, SupplierRequest request);
}
