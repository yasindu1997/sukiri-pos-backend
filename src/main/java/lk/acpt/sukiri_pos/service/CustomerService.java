package lk.acpt.sukiri_pos.service;

import org.springframework.data.domain.Pageable;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.CustomerRequest;
import lk.acpt.sukiri_pos.dto.response.CustomerDetailsResponse;
import lk.acpt.sukiri_pos.dto.response.CustomerResponse;

public interface CustomerService {

    PageResponse<CustomerResponse> search(String search, boolean activeOnly, Pageable pageable);

    CustomerDetailsResponse getDetails(Long id);

    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);
}
