package com.revplay.user.service;

import com.revplay.security.AuthenticatedUserPrincipal;
import com.revplay.user.dto.request.UpdateUserRoleRequest;
import com.revplay.user.dto.request.UpdateUserStatusRequest;
import com.revplay.user.dto.response.SimpleMessageResponse;

public interface UserAccountAdminService {

    SimpleMessageResponse updateStatus(Long userId, UpdateUserStatusRequest request, AuthenticatedUserPrincipal admin);

    SimpleMessageResponse updateRole(Long userId, UpdateUserRoleRequest request, AuthenticatedUserPrincipal admin);
}


