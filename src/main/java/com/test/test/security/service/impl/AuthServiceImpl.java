package com.test.test.security.service.impl;

import com.test.test.exception.BadRequestException;
import com.test.test.exception.InvalidCredentialsException;
import com.test.test.exception.NotFoundException;
import com.test.test.modul.User;
import com.test.test.modul.enums.Role;
import com.test.test.security.dto.LoginRequest;
import com.test.test.security.dto.RegisterRequest;
import com.test.test.security.dto.ResetPasswordRequest;
import com.test.test.security.dto.TokenResponse;
import com.test.test.security.service.JwtService;
import com.test.test.security.service.RedisService;
import com.test.test.security.service.SmtpMailService;
import com.test.test.security.service.interfaces.AuthService;
import com.test.test.service.interfaces.LogService;
import com.test.test.service.interfaces.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final String REFRESH_TOKEN_HEADER = "refresh_token_";

    private final String FORGET_PASSWORD_HEADER = "refresh_token_";

    private final String ACCESS_RESET_PASSWORD = "access_reset_password_";

    private final UserService userService;

    private final RedisService redisService;

    private final JwtService jwtService;

    private final SmtpMailService emailService;

    private final PasswordEncoder passwordEncoder;

    private final LogService logService;

    @Value("${app.name}")
    private String appName;

    @Override
    public String register(RegisterRequest request) {
        log.info("User is registering :{}", request.email());
        if (userService.existsByEmail(request.email()))
            throw new BadRequestException("Mail is exist.");

        if (userService.existsByUserName(request.userName()))
            throw new BadRequestException("User name is exist.");

        User user = User.builder()
                .email(request.email())
                .role(Role.USER)
                .password(passwordEncoder.encode(request.password()))
                .username(request.userName())
                .build();

        User save = userService.save(user);
        String message = "User registered successfully. UserName :".concat(request.userName());
        log.info(message);
        logService.save(message, save);
        return message;
    }

    @Override
    @Transactional
    public TokenResponse login(LoginRequest request) {
        log.info("User logging :{}", request.userName());
        User user = userService.getByUserName(request.userName());
        if (!passwordEncoder.matches(request.password(), user.getPassword()))
            throw new InvalidCredentialsException("Password is wrong.");

        if (!user.isActive())
            throw new InvalidCredentialsException("User is not active.");

        String accessToken = jwtService.generateAccessToken(request.userName());
        String refreshToken = jwtService.generateRefreshToken(request.userName());

        log.info("User logged in :{}", request.userName());
        return new TokenResponse(accessToken, refreshToken, user.getRole());
    }

    @Override
    public void logout(String refreshToken) {
        redisService.deleteContent(REFRESH_TOKEN_HEADER, refreshToken);
        log.info("User logged out :{}", refreshToken);
    }

    @Override
    @Transactional
    public TokenResponse refresh(String refreshToken) {
        log.info("Token is refreshing :{}", refreshToken);
        String userName = redisService.getContent(REFRESH_TOKEN_HEADER, refreshToken);
        if (userName == null)
            throw new InvalidCredentialsException("Token is wrong. (User not found in db which get in redis)");

        redisService.deleteContent(REFRESH_TOKEN_HEADER, userName);

        String accessToken = jwtService.generateAccessToken(userName);
        String newRefreshToken = jwtService.generateRefreshToken(userName);

        User user = userService.getByUserName(userName);
        log.info("Token refreshed :{}", userName);
        return new TokenResponse(accessToken, newRefreshToken, user.getRole());
    }

    @Override
    public void forgetPassword(String email) {
        log.info("User forget password :{}", email);
        if (!userService.existsByEmail(email))
            throw new NotFoundException("Email not found");

        int randomCode = (int) (Math.random() * 900000) + 100000;

        emailService.sendEmail(
                email, appName + " Verification code", "Your code: " + randomCode);

        redisService.saveContent(
                FORGET_PASSWORD_HEADER, email, String.valueOf(randomCode), (long) (2 * 60 * 1000));
    }

    @Override
    public String verifyEmailCode(String email, String code) {
        log.info("Verification code checking:{}", email);
        String redisCode = redisService.getContent(FORGET_PASSWORD_HEADER, email);

        if (redisCode == null || !redisCode.equals(code))
            throw new BadRequestException("Code is wrong.");

        redisService.deleteContent(FORGET_PASSWORD_HEADER, email);
        UUID uuid = UUID.randomUUID();
        redisService.saveContent(ACCESS_RESET_PASSWORD, email, uuid.toString(), (long) 10 * 60 * 1000);
        return uuid.toString();
    }

    @Override
    public String resetPassword(ResetPasswordRequest request) {
        log.info("Password is changing :{}", request.email());
        String redisUuid = redisService.getContent(ACCESS_RESET_PASSWORD, request.email());
        if (redisUuid == null || !redisUuid.equals(request.uuid()))
            return "Please don't try to hack me. I know who you are. My eyes on you.";

        redisService.deleteContent(ACCESS_RESET_PASSWORD, request.email());
        User user = userService.getByEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        userService.save(user);
        log.info("User password changed :{}", request.email());
        return "Your password is changed successfully.";
    }

    @Override
    public TokenResponse resetCurrentUserPassword(String oldPassword, String newPassword) {
        log.info("Current user password is changing");
        User user = userService.getCurrentUser();
        if (!passwordEncoder.matches(oldPassword, user.getPassword()))
            throw new InvalidCredentialsException("Old password is wrong");

        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);

        String email = user.getEmail();
        log.info("Current user password is changed successfully :{}", email);
        return new TokenResponse(jwtService.generateAccessToken(email),
                jwtService.generateRefreshToken(email), user.getRole());
    }
}
