package lk.acpt.sukiri_pos.service;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.PurchaseRequest;
import lk.acpt.sukiri_pos.dto.response.PurchaseResponse;

public interface PurchaseService {

    PageResponse<PurchaseResponse> search(LocalDate from, LocalDate to, Long supplierId, Pageable pageable);

    PurchaseResponse getById(Long id);

    PurchaseResponse create(PurchaseRequest request);
}
