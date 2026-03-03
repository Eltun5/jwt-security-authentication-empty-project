package com.test.test.security.controller;

import com.test.test.dto.response.ApiResponse;
import com.test.test.security.dto.LoginRequest;
import com.test.test.security.dto.RegisterRequest;
import com.test.test.security.dto.ResetPasswordRequest;
import com.test.test.security.dto.TokenResponse;
import com.test.test.security.service.interfaces.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Endpoints for user authentication operations")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register",
            description = "Creates new account and returns a success message")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody @Valid RegisterRequest request) {
        String register = authService.register(request);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.CREATED,
                        register,
                        null));
    }

    @PostMapping("/login")
    @Operation(summary = "Login a user",
            description = "Authenticates the user and returns an access and refresh token")
    public ResponseEntity<ApiResponse<TokenResponse>> login(@RequestBody @Valid LoginRequest request) {
        TokenResponse tokenResponse = authService.login(request);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "Login successful",
                        tokenResponse));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout a user",
            description = "Logs out the user and invalidates the session")
    public ResponseEntity<ApiResponse<String>> logout(@RequestParam
                                                      @Schema(defaultValue = "player@gmail.com")
                                                      String email) {
        authService.logout(email);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "User logged out",
                        null));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token",
            description = "Generates a new access token using the refresh token")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(@RequestParam String refreshToken) {
        TokenResponse tokenResponse = authService.refresh(refreshToken);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "Refresh successful",
                        tokenResponse));
    }

    @PostMapping("/forget-password")
    @Operation(summary = "Forget password",
            description = "Sends a password reset code to the provided email address")
    public ResponseEntity<ApiResponse<String>> forgetPassword(@RequestParam
                                                              @Email
                                                              @Schema(defaultValue = "player@gmail.com")
                                                              String email) {
        authService.forgetPassword(email);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "Verification code sent to the email",
                        null));
    }

    @PostMapping("/verify-email-code")
    @Operation(summary = "Verify email code",
            description = "Verifies the code sent to the user's email for password reset or account verification")
    public ResponseEntity<ApiResponse<String>> verifyEmailCode(@RequestParam
                                                               @Email
                                                               @Schema(defaultValue = "player@gmail.com")
                                                               String email,
                                                               @RequestParam
                                                               @Schema(defaultValue = "123456")
                                                               String code) {
        String message = authService.verifyEmailCode(email, code);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "Verification code verified successfully",
                        message));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password",
            description = "Resets the user's password using email, new password, and a valid reset identifier (UUID)")
    public ResponseEntity<ApiResponse<String>> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        String message = authService.resetPassword(request);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        message,
                        null));
    }

    @PostMapping("/reset-password-current")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Reset password",
            description = "Resets the current user's password using email, new password.")
    public ResponseEntity<ApiResponse<TokenResponse>> resetPassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        TokenResponse tokenResponse = authService.resetCurrentUserPassword(oldPassword, newPassword);
        return ResponseEntity.ok(
                ApiResponse.build(
                        HttpStatus.OK,
                        "Current password reset successful",
                        tokenResponse));
    }
}