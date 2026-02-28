package com.revplay.user.service.impl;

import com.revplay.user.service.UserAccountAdminService;
import com.revplay.user.dto.request.UpdateUserRoleRequest;
import com.revplay.user.dto.request.UpdateUserStatusRequest;
import com.revplay.user.dto.response.SimpleMessageResponse;
import com.revplay.user.entity.UserEntity;
import com.revplay.user.enums.UserRole;
import com.revplay.user.exception.AuthNotFoundException;
import com.revplay.user.repository.UserRepository;
import com.revplay.audit.entity.AuditActionType;
import com.revplay.audit.entity.AuditEntityType;
import com.revplay.audit.service.AuditLogService;
import com.revplay.security.AuthenticatedUserPrincipal;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountAdminServiceImpl implements UserAccountAdminService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserAccountAdminService.class);

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public UserAccountAdminServiceImpl(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public SimpleMessageResponse updateStatus(Long userId, UpdateUserStatusRequest request, AuthenticatedUserPrincipal admin) {
        LOGGER.info("Updating account status for userId={}", userId);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthNotFoundException("User not found"));

        user.setIsActive(request.isActive());
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        auditLogService.logInternal(
                AuditActionType.ACCOUNT_STATUS_UPDATE,
                admin.userId(),
                AuditEntityType.USER,
                userId,
                "is_active set to " + request.isActive()
        );
        return new SimpleMessageResponse("Account status updated");
    }

    @Transactional
    public SimpleMessageResponse updateRole(Long userId, UpdateUserRoleRequest request, AuthenticatedUserPrincipal admin) {
        LOGGER.info("Updating role for userId={}", userId);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthNotFoundException("User not found"));

        UserRole oldRole = user.getRole();
        UserRole newRole = UserRole.from(request.role());
        user.setRole(newRole);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        auditLogService.logInternal(
                AuditActionType.ROLE_CHANGED,
                admin.userId(),
                AuditEntityType.USER,
                userId,
                "Role changed from " + oldRole.name() + " to " + newRole.name()
        );
        return new SimpleMessageResponse("User role updated");
    }
}


