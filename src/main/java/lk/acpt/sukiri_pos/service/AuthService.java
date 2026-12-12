package lk.acpt.sukiri_pos.service;

import lk.acpt.sukiri_pos.dto.request.ChangePasswordRequest;
import lk.acpt.sukiri_pos.dto.request.LoginRequest;
import lk.acpt.sukiri_pos.dto.response.LoginResponse;
import lk.acpt.sukiri_pos.dto.response.UserResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UserResponse currentUser();

    void changePassword(ChangePasswordRequest request);
}
