package com.commerce.api_gateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthenticationFilter implements GlobalFilter, Ordered {

    private final Builder webClientBuilder;


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();


        List<String> openApiEndpoints = List.of(
                "/user-service/v1/auth/login",
                "/user-service/v1/auth/register",
                "/user-service/v1/auth/validate",
                "/user-service/v1/auth/refresh"
        );

        // Jika request menuju rute terbuka, langsung loloskan tanpa cek token
        boolean isOpenApi = openApiEndpoints.stream().anyMatch(path::contains);
        if (isOpenApi) {
            return chain.filter(exchange);
        }

        // 2. Cek apakah header Authorization ada
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            return onError(exchange, "Header Authorization tidak ditemukan", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Format token tidak valid (Harus Bearer)", HttpStatus.UNAUTHORIZED);
        }

        // Ambil token murni tanpa kata "Bearer "
        String token = authHeader.substring(7);

        // 3. Panggil internal endpoint `/validate` di user-service via WebClient
        // Gunakan nama service yang terdaftar di Eureka, contoh: USER-SERVICE
        return webClientBuilder.build()
                .get()
                .uri("http://USER-SERVICE/user-service/v1/auth/validate")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity() // Kita hanya butuh status HTTP response nya (200 OK / 401)
                .flatMap(response -> {
                    // Jika sukses (200 OK), berarti token valid di DB & belum expired. Teruskan request!
                    return chain.filter(exchange);
                })
                .onErrorResume(error -> {
                    // Jika user-service merespons error (misal 401 / token sudah dihapus saat logout)
                    return onError(exchange, "Token tidak valid atau sudah kedaluwarsa", HttpStatus.UNAUTHORIZED);
                });
    }

    // Helper method untuk memotong request dan mengembalikan response error 401
    private Mono<Void> onError(ServerWebExchange exchange, String err, HttpStatus httpStatus) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(httpStatus);

        // Opsional: Kamu bisa menuliskan response body custom di sini jika diinginkan
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        return -1; // Memastikan filter ini berjalan paling awal dibanding filter lainnya
    }
}
