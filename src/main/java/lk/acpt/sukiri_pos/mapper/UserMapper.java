package lk.acpt.sukiri_pos.mapper;

import org.mapstruct.Mapper;

import lk.acpt.sukiri_pos.dto.response.UserResponse;
import lk.acpt.sukiri_pos.entity.User;

@Mapper
public interface UserMapper {

    UserResponse toResponse(User user);
}
