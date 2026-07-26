package com.commerce.user_service.service;

import com.commerce.user_service.dto.CommonResponse;
import com.commerce.user_service.dto.LoginRequest;
import com.commerce.user_service.dto.RegisterRequest;
import org.springframework.http.ResponseEntity;

public interface UserService {
    ResponseEntity<CommonResponse> registerUser(RegisterRequest request) ;

    ResponseEntity<CommonResponse> loginUser(LoginRequest request) ;

    ResponseEntity<CommonResponse> logoutUser(String bearerToken) ;

    ResponseEntity<CommonResponse> validateToken(String bearerToken) ;

    ResponseEntity<CommonResponse> refreshToken(com.commerce.user_service.dto.RefreshTokenRequest request) ;
}
