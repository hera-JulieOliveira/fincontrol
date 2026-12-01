package com.fincontrol.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
