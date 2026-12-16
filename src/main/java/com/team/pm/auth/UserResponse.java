package com.team.pm.auth;

public record UserResponse(Long id, String fullName, String email, Role role, Long organizationId) {}