package com.team.pm.auth;

import com.team.pm.tenant.Organization;
import com.team.pm.tenant.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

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
}