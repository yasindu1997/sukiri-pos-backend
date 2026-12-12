package lk.acpt.sukiri_pos.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.SupplierRequest;
import lk.acpt.sukiri_pos.dto.response.SupplierResponse;
import lk.acpt.sukiri_pos.entity.Supplier;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.SupplierMapper;
import lk.acpt.sukiri_pos.repository.SupplierRepository;
import lk.acpt.sukiri_pos.service.SupplierService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SupplierResponse> findAll(boolean activeOnly) {
        return supplierRepository.findAllByOrderByNameAsc().stream()
                .filter(s -> !activeOnly || s.isActive())
                .map(supplierMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SupplierResponse create(SupplierRequest request) {
        Supplier supplier = supplierMapper.toEntity(request);
        supplier.setName(request.name().trim());
        return supplierMapper.toResponse(supplierRepository.save(supplier));
    }

    @Override
    @Transactional
    public SupplierResponse update(Long id, SupplierRequest request) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        supplierMapper.updateEntity(request, supplier);
        supplier.setName(request.name().trim());
        return supplierMapper.toResponse(supplier);
    }
}
