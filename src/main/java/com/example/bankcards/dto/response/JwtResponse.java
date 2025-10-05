package com.example.bankcards.dto.response;

public record JwtResponse(String token, long expiresInSeconds, String tokenType) {
    public JwtResponse(String token, long expiresInSeconds) {
        this(token, expiresInSeconds, "Bearer");
    }
}
