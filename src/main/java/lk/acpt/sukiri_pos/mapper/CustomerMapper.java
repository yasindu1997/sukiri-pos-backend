package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;

import lk.acpt.sukiri_pos.dto.response.CustomerResponse;
import lk.acpt.sukiri_pos.entity.Customer;

@Mapper
public interface CustomerMapper {

    CustomerResponse toResponse(Customer customer);
}
