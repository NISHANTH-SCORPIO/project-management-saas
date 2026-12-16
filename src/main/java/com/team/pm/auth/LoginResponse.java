package com.team.pm.auth;

public record LoginResponse(String token, UserResponse user) {}