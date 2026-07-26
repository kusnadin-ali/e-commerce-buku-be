package com.commerce.user_service.controller;

import com.commerce.user_service.dto.CommonResponse;
import com.commerce.user_service.dto.LoginRequest;
import com.commerce.user_service.dto.RefreshTokenRequest;
import com.commerce.user_service.dto.RegisterRequest;
import com.commerce.user_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<CommonResponse> registerUser(@RequestBody RegisterRequest registerRequest) {
        return userService.registerUser(registerRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<CommonResponse> loginUser(@RequestBody LoginRequest loginRequest) {
        return userService.loginUser(loginRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<CommonResponse> logoutUser(@RequestHeader("Authorization") String bearerToken) {
        return userService.logoutUser(bearerToken);
    }

    @GetMapping("/validate")
    public ResponseEntity<CommonResponse> validateUser(@RequestHeader("Authorization") String bearerToken) {
        return userService.validateToken(bearerToken);
    }

    @PostMapping("/refresh")
    public ResponseEntity<CommonResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return userService.refreshToken(request);
    }
}
