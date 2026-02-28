package com.revplay.user.service;

import com.revplay.user.dto.request.ChangePasswordRequest;
import com.revplay.user.dto.request.ForgotPasswordRequest;
import com.revplay.user.dto.request.LoginRequest;
import com.revplay.user.dto.request.RefreshTokenRequest;
import com.revplay.user.dto.request.RegisterRequest;
import com.revplay.user.dto.request.ResetPasswordRequest;
import com.revplay.user.dto.response.AuthTokenResponse;
import com.revplay.user.dto.response.ForgotPasswordResponse;
import com.revplay.user.dto.response.SimpleMessageResponse;

public interface AuthService {

    AuthTokenResponse register(RegisterRequest request);

    AuthTokenResponse login(LoginRequest request, String clientKey);

    AuthTokenResponse refreshToken(RefreshTokenRequest request);

    SimpleMessageResponse logout(String bearerToken);

    ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request, String clientKey);

    SimpleMessageResponse resetPassword(ResetPasswordRequest request);

    SimpleMessageResponse changePassword(Long userId, ChangePasswordRequest request);
}


