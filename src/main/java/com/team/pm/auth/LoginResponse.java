package com.team.pm.auth;

public record LoginResponse(String token, String refreshToken, UserResponse user) {}