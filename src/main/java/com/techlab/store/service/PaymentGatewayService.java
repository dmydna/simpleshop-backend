package com.techlab.store.service;

import java.util.Date;

import org.springframework.stereotype.Service;

import com.techlab.store.dto.PaymentSessionContext;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Service
public class PaymentGatewayService {

    private final String secretKey;

    // HACK: Usamos la misma secret_key que security 
    public PaymentGatewayService(
        @Value("${app.jwt.secret}") String secretKey
    ) {
        this.secretKey = secretKey;
    }

    public String generateToken(Long orderId, String userEmail) {
        log.info("🔔 Generando token de compra para la order con id {} ...", orderId);
        try {
            return Jwts.builder()
                    .setSubject(String.valueOf(orderId))
                    .claim("userEmail", userEmail)
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 10)) // 10 min
                    .signWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
                    .compact();
        } catch (Exception e) {
            throw new RuntimeException("Error generando token", e);
        }
    }

    public Boolean validateToken(String token, PaymentSessionContext expectedContext) {
        log.info("🔔 Validando token de compra ...");
        try {
            Jws<Claims> claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes()))
                    .build()
                    .parseClaimsJws(token);

            String tokenOrderId = claims.getBody().getSubject();
            String tokenEmail = claims.getBody().get("userEmail", String.class);

            log.info("✅ Token válido para order_id: {}, user_mail: {} ...", tokenOrderId, tokenEmail);
            boolean matchesEmail = expectedContext.email().equals(tokenEmail);
            boolean matchesOrder = String.valueOf(expectedContext.orderId()).equals(tokenOrderId);

            return matchesEmail && matchesOrder;
        } catch (Exception e) {
            throw new RuntimeException("Token inválido o expirado", e);
        }
    }
}