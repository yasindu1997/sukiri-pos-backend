package lk.acpt.sukiri_pos.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.common.PageResponse;
import lk.acpt.sukiri_pos.dto.request.CustomerRequest;
import lk.acpt.sukiri_pos.dto.response.CustomerDetailsResponse;
import lk.acpt.sukiri_pos.dto.response.CustomerResponse;
import lk.acpt.sukiri_pos.entity.Customer;
import lk.acpt.sukiri_pos.entity.Order;
import lk.acpt.sukiri_pos.entity.enums.OrderStatus;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.CustomerMapper;
import lk.acpt.sukiri_pos.mapper.OrderMapper;
import lk.acpt.sukiri_pos.repository.CustomerRepository;
import lk.acpt.sukiri_pos.repository.OrderRepository;
import lk.acpt.sukiri_pos.service.CustomerService;
import lk.acpt.sukiri_pos.util.MoneyUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final CustomerMapper customerMapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(String search, boolean activeOnly, Pageable pageable) {
        String q = search == null || search.isBlank() ? null : search.trim();
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("name"));
        return PageResponse.of(customerRepository.search(q, activeOnly, sorted), customerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailsResponse getDetails(Long id) {
        Customer customer = find(id);
        List<Order> orders = orderRepository.findByCustomerIdOrderByCreatedAtDesc(id);
        List<Order> paid = orders.stream().filter(o -> o.getStatus() == OrderStatus.PAID).toList();
        BigDecimal spent = paid.stream().map(Order::getGrandTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CustomerDetailsResponse(customerMapper.toResponse(customer), paid.size(), MoneyUtils.scale(spent),
                orders.stream().map(orderMapper::toSummary).toList());
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("A customer with phone " + request.phone() + " already exists");
        }
        Customer customer = new Customer();
        apply(customer, request);
        return customerMapper.toResponse(customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = find(id);
        if (customerRepository.existsByPhoneAndIdNot(request.phone(), id)) {
            throw new DuplicateResourceException("A customer with phone " + request.phone() + " already exists");
        }
        apply(customer, request);
        return customerMapper.toResponse(customer);
    }

    private void apply(Customer c, CustomerRequest r) {
        c.setName(r.name().trim());
        c.setPhone(r.phone());
        c.setAddress(blankToNull(r.address()));
        c.setEmail(blankToNull(r.email()));
        c.setNotes(blankToNull(r.notes()));
        if (r.active() != null) {
            c.setActive(r.active());
        }
    }

    private Customer find(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
