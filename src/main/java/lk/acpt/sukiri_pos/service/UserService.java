package lk.acpt.sukiri_pos.service;

import java.util.List;

import lk.acpt.sukiri_pos.dto.request.ResetPasswordRequest;
import lk.acpt.sukiri_pos.dto.request.UserCreateRequest;
import lk.acpt.sukiri_pos.dto.request.UserUpdateRequest;
import lk.acpt.sukiri_pos.dto.response.UserResponse;
import lk.acpt.sukiri_pos.entity.User;

public interface UserService {

    List<UserResponse> findAll();

    UserResponse create(UserCreateRequest request);

    UserResponse update(Long id, UserUpdateRequest request);

    void resetPassword(Long id, ResetPasswordRequest request);

    /** Entity lookup for other services (never returned to controllers). */
    User getEntity(Long id);

    /** The logged-in user as an entity. */
    User currentUserEntity();
}
