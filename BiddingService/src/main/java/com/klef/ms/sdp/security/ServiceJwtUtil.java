package com.klef.ms.sdp.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class ServiceJwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    private SecretKey getSigningKey() {

        byte[] keyBytes =
                Decoders.BASE64.decode(
                        secret
                );

        return Keys.hmacShaKeyFor(
                keyBytes
        );
    }

    public String generateServiceToken() {

        return Jwts.builder()
                .subject("BiddingService")
                .claim(
                        "role",
                        "SERVICE"
                )
                .issuedAt(
                        new Date()
                )
                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + 300000
                        )
                )
                .signWith(
                        getSigningKey()
                )
                .compact();
    }
}