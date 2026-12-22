package com.team.pm.auth;

import com.team.pm.security.JwtService;
import com.team.pm.tenant.Organization;
import com.team.pm.tenant.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        Organization org = new Organization();
        org.setName(request.organizationName());
        organizationRepository.save(org);

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ADMIN);
        user.setOrganization(org);
        userRepository.save(user);

        return new UserResponse(user.getId(), user.getFullName(),
                user.getEmail(), user.getRole(), org.getId());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return buildLoginResponse(user);
    }

    @Transactional
    public LoginResponse refresh(String tokenValue) {
        RefreshToken old = refreshTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

        if (old.isRevoked() || old.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        User user = old.getUser();
        if (!user.isActive()) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        old.setRevoked(true);
        return buildLoginResponse(user);
    }

    @Transactional
    public void logout(String tokenValue) {
        refreshTokenRepository.findByToken(tokenValue)
                .ifPresent(t -> t.setRevoked(true));
    }

    private LoginResponse buildLoginResponse(User user) {
        Long orgId = user.getOrganization().getId();
        String accessToken = jwtService.generateToken(
                user.getId(), user.getEmail(), user.getRole().name(), orgId);

        RefreshToken rt = new RefreshToken();
        rt.setToken(UUID.randomUUID() + "-" + UUID.randomUUID());
        rt.setUser(user);
        rt.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshTokenRepository.save(rt);

        UserResponse response = new UserResponse(user.getId(), user.getFullName(),
                user.getEmail(), user.getRole(), orgId);
        return new LoginResponse(accessToken, rt.getToken(), response);
    }
}