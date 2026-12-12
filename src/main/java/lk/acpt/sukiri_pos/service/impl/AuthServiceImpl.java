package lk.acpt.sukiri_pos.service.impl;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.ChangePasswordRequest;
import lk.acpt.sukiri_pos.dto.request.LoginRequest;
import lk.acpt.sukiri_pos.dto.response.LoginResponse;
import lk.acpt.sukiri_pos.dto.response.UserResponse;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.exception.BusinessValidationException;
import lk.acpt.sukiri_pos.mapper.UserMapper;
import lk.acpt.sukiri_pos.repository.UserRepository;
import lk.acpt.sukiri_pos.security.JwtService;
import lk.acpt.sukiri_pos.service.AuthService;
import lk.acpt.sukiri_pos.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        if (!user.isActive()) {
            throw new BadCredentialsException("Account is deactivated");
        }
        log.info("User {} logged in", user.getUsername());
        return new LoginResponse(jwtService.generateToken(user), jwtService.getExpirationMs(),
                userMapper.toResponse(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser() {
        return userMapper.toResponse(userService.currentUserEntity());
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = userService.currentUserEntity();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw BusinessValidationException.field("currentPassword", "Current password is incorrect");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw BusinessValidationException.field("newPassword", "New password must be different");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setMustChangePassword(false);
    }
}
