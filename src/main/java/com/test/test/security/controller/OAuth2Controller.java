package com.test.test.security.controller;

import com.test.test.dto.response.ApiResponse;
import com.test.test.security.dto.TokenResponse;
import com.test.test.security.service.OAuth2Service;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/oauth2")
@Tag(name = "OAuth2", description = "Endpoints for OAuth2 authentication operations")
public class OAuth2Controller {
    private final OAuth2Service oAuth2Service;

    @GetMapping("/login")
    @Operation(summary = "Login", description = "Login with OAuth2")
    public ResponseEntity<ApiResponse<TokenResponse>> getLogin(@RequestParam String id) {
        TokenResponse token = oAuth2Service.getToken(id);
        return ResponseEntity.ok(
                ApiResponse.build(HttpStatus.OK, "Login successful", token));
    }
}
