package lk.acpt.sukiri_pos.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.ResetPasswordRequest;
import lk.acpt.sukiri_pos.dto.request.UserCreateRequest;
import lk.acpt.sukiri_pos.dto.request.UserUpdateRequest;
import lk.acpt.sukiri_pos.dto.response.UserResponse;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.Role;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.exception.DuplicateResourceException;
import lk.acpt.sukiri_pos.exception.ResourceNotFoundException;
import lk.acpt.sukiri_pos.mapper.UserMapper;
import lk.acpt.sukiri_pos.repository.UserRepository;
import lk.acpt.sukiri_pos.security.SecurityUtils;
import lk.acpt.sukiri_pos.service.UserService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAllByOrderByFullNameAsc().stream().map(userMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String username = request.username().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken");
        }
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        user.setMustChangePassword(true);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getEntity(id);
        boolean isSelf = Objects.equals(id, SecurityUtils.currentUserId());
        if (isSelf && !request.active()) {
            throw new BusinessValidationException("You cannot deactivate your own account");
        }
        if (isSelf && request.role() != Role.ADMIN) {
            throw new BusinessValidationException("You cannot remove your own admin role");
        }
        boolean losesAdmin = user.isAdmin() && user.isActive()
                && (request.role() != Role.ADMIN || !request.active());
        if (losesAdmin && userRepository.countByRoleAndActiveTrue(Role.ADMIN) <= 1) {
            throw new BusinessValidationException("At least one active admin is required");
        }
        user.setFullName(request.fullName().trim());
        user.setRole(request.role());
        user.setActive(request.active());
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest request) {
        User user = getEntity(id);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(true);
    }

    @Override
    @Transactional(readOnly = true)
    public User getEntity(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Override
    @Transactional(readOnly = true)
    public User currentUserEntity() {
        return getEntity(SecurityUtils.currentUserId());
    }
}
