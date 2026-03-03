package com.test.test.security.dto;

import com.test.test.modul.enums.Role;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        Role role
) {
}
