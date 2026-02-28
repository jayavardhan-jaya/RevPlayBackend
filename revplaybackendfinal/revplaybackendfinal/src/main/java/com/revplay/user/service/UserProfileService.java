package com.revplay.user.service;

import com.revplay.security.AuthenticatedUserPrincipal;
import com.revplay.user.dto.request.UpdateProfileRequest;
import com.revplay.user.dto.response.UserProfileResponse;

public interface UserProfileService {

    UserProfileResponse getProfile(Long userId, AuthenticatedUserPrincipal principal);

    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request, AuthenticatedUserPrincipal principal);
}


