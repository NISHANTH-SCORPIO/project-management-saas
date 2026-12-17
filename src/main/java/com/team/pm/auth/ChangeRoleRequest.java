package com.team.pm.auth;

import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull Role role) {}