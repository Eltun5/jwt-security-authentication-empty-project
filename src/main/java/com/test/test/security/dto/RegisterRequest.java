package com.test.test.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotBlank @Size(min = 5, max = 50)
                              @Schema(defaultValue = "User Name")
                              String userName,
                              @Email @Schema(defaultValue = "player@gmail.com") String email,
                              @NotBlank @Size(min = 8)
                              @Schema(defaultValue = "Example123")
                              String password) {
}
