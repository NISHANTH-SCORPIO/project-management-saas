package com.team.pm.security;

public record AuthUser(Long userId, String email, Long organizationId, String role) {}