package com.commerce.user_service.service;

import com.commerce.user_service.dto.CommonResponse;
import com.commerce.user_service.dto.LoginRequest;
import com.commerce.user_service.dto.LoginResponse;
import com.commerce.user_service.dto.RegisterRequest;
import com.commerce.user_service.model.TokenModel;
import com.commerce.user_service.model.User;
import com.commerce.user_service.repository.TokenRepository;
import com.commerce.user_service.repository.UserRepository;
import com.commerce.user_service.utils.JwtUtil;
import com.commerce.user_service.utils.ResponseUtil;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.commerce.user_service.constant.ApiConstant;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    @Override
    public ResponseEntity<CommonResponse> registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseUtil.failed("email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(ApiConstant.CUSTOMER_ROLE);
        userRepository.save(user);


        return ResponseUtil.success("Successfully registered user");
    }

    @Override
    public ResponseEntity<CommonResponse> loginUser(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isEmpty()){
            return ResponseUtil.failed("Invalid email or password");
        }
        User user = userOptional.get();
        if (!passwordEncoder.matches(request.getPassword(),user.getPassword())){
            return ResponseUtil.failed("Invalid email or password");
        }
        long expirationMillis = jwtUtil.getExpirationTime();
        LocalDateTime expTime = LocalDateTime.now().plus(expirationMillis, ChronoUnit.MILLIS);

        Optional<TokenModel> tokenModelOptional = tokenRepository.findByEmail(user.getEmail());
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
        TokenModel tokenModel;
        if (tokenModelOptional.isPresent()){
            tokenModel = tokenModelOptional.get();
            tokenModel.setToken(token);
            tokenModel.setExpiration(expTime);
            tokenModel.setLoginAt(LocalDateTime.now());
        } else {
            tokenModel = new TokenModel();
            tokenModel.setEmail(user.getEmail());
            tokenModel.setToken(token);
            tokenModel.setExpiration(expTime);
            tokenModel.setLoginAt(LocalDateTime.now());
        }

        tokenRepository.save(tokenModel);

        LoginResponse loginResponse = new LoginResponse(token, user.getEmail());
        return ResponseUtil.success("Successfully logged in", loginResponse);
    }

    @Override
    public ResponseEntity<CommonResponse> logoutUser(String bearerToken) {
        if (!bearerToken.isEmpty() && bearerToken.startsWith("Bearer ")) {
            String actualToken = bearerToken.substring(7);
            tokenRepository.deleteByToken(actualToken);
            return ResponseUtil.success("Successfully logged out");
        }
        throw new IllegalArgumentException("Invalid token");
    }

    @Override
    public ResponseEntity<CommonResponse> validateToken(String bearerToken) {
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            try {
                jwtUtil.extractUsername(token);

                Optional<TokenModel> tokenModelOptional = tokenRepository.findByToken(token);

                if(tokenModelOptional.isPresent()){
                    return ResponseUtil.success("Token is valid");
                }
            } catch (Exception e) {
                return ResponseUtil.failedWithStatus(HttpStatus.UNAUTHORIZED,"Invalid token or Expired");
            }
        }
        return ResponseUtil.failedWithStatus(HttpStatus.UNAUTHORIZED,"Invalid token or Expired");
    }
}
