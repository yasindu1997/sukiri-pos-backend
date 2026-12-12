package lk.acpt.sukiri_pos.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.dto.request.ApprovalRequest;
import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.exception.ApprovalRequiredException;
import lk.acpt.sukiri_pos.exception.InvalidApprovalException;
import lk.acpt.sukiri_pos.repository.UserRepository;
import lk.acpt.sukiri_pos.service.AdminApprovalService;
import lk.acpt.sukiri_pos.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminApprovalServiceImpl implements AdminApprovalService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public User requireApproval(ApprovalRequest approval, String action) {
        User current = userService.currentUserEntity();
        if (current.isAdmin()) {
            return current;
        }
        if (approval == null || isBlank(approval.username()) || isBlank(approval.password())) {
            throw new ApprovalRequiredException("Admin approval is required to " + action);
        }
        User approver = userRepository.findByUsername(approval.username().trim())
                .filter(u -> passwordEncoder.matches(approval.password(), u.getPasswordHash()))
                .orElseThrow(() -> new InvalidApprovalException("Invalid admin username or password"));
        if (!approver.isActive() || !approver.isAdmin()) {
            throw new InvalidApprovalException("Approver must be an active admin");
        }
        log.info("Admin {} approved '{}' for {}", approver.getUsername(), action, current.getUsername());
        return approver;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
