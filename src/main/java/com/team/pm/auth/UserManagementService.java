package com.team.pm.auth;

import com.team.pm.security.SecurityUtils;
import com.team.pm.tenant.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Long orgId = SecurityUtils.getCurrentOrgId();

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setOrganization(organizationRepository.getReferenceById(orgId));
        userRepository.save(user);

        return toResponse(user, orgId);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        Long orgId = SecurityUtils.getCurrentOrgId();
        return userRepository.findByOrganizationId(orgId).stream()
                .map(u -> toResponse(u, orgId))
                .toList();
    }

    @Transactional
    public UserResponse changeRole(Long userId, Role newRole) {
        Long orgId = SecurityUtils.getCurrentOrgId();
        User user = findInOrg(userId, orgId);

        if (user.getId().equals(SecurityUtils.getCurrentUser().userId())) {
            throw new IllegalArgumentException("You cannot change your own role");
        }
        user.setRole(newRole);
        return toResponse(user, orgId);
    }

    @Transactional
    public UserResponse deactivate(Long userId) {
        Long orgId = SecurityUtils.getCurrentOrgId();
        User user = findInOrg(userId, orgId);

        if (user.getId().equals(SecurityUtils.getCurrentUser().userId())) {
            throw new IllegalArgumentException("You cannot deactivate yourself");
        }
        user.setActive(false);
        refreshTokenRepository.revokeAllByUserId(user.getId());
        return toResponse(user, orgId);

    }

    private User findInOrg(Long userId, Long orgId) {
        return userRepository.findByIdAndOrganizationId(userId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private UserResponse toResponse(User user, Long orgId) {
        return new UserResponse(user.getId(), user.getFullName(),
                user.getEmail(), user.getRole(), orgId);
    }
}