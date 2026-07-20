package com.commerce.user_service.config;

import com.commerce.user_service.repository.TokenRepository;
import com.commerce.user_service.utils.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        String username = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                username = jwtUtil.extractUsername(jwt);
            } catch (Exception e) {
                logger.error("Validasi JWT Gagal: " + e.getMessage());
            }
        }

        // 3. Jika token secara format valid dan user belum terautentikasi di context Spring
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Pengecekan krusial: Apakah token masih ada di tabel tokens database?
            boolean isTokenExistsInDb = tokenRepository.findByToken(jwt).isPresent();

            if (isTokenExistsInDb) {
                // Buat token autentikasi internal Spring Security
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username, null, new ArrayList<>() // Sementara kosongkan authorities/role untuk mempermudah test
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Simpan ke context. Ini yang membuat request dianggap "Authenticated" oleh Spring
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Teruskan request ke filter selanjutnya atau ke Controller
        filterChain.doFilter(request, response);
    }
}
