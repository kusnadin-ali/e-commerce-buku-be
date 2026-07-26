package com.commerce.user_service.repository;

import com.commerce.user_service.model.TokenModel;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<TokenModel,String> {

    Optional<TokenModel> findByEmail(String token);

    @Transactional
    void deleteByToken(String token);

    Optional<TokenModel> findByToken(String token);

    Optional<TokenModel> findByRefreshToken(String refreshToken);
}
