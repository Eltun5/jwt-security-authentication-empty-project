package com.test.test.security.service.interfaces;

import com.test.test.security.dto.LoginRequest;
import com.test.test.security.dto.RegisterRequest;
import com.test.test.security.dto.ResetPasswordRequest;
import com.test.test.security.dto.TokenResponse;

public interface AuthService {
    String register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    void logout(String username);

    TokenResponse refresh(String refreshToken);

    void forgetPassword(String email);

    String verifyEmailCode(String email, String  code);

    String resetPassword(ResetPasswordRequest request);

    TokenResponse resetCurrentUserPassword(String oldPassword, String newPassword);
}