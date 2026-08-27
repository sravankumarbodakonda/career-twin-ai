package com.careertwin.api.service;

import com.careertwin.api.dto.auth.AuthResponse;
import com.careertwin.api.dto.auth.LoginRequest;
import com.careertwin.api.dto.auth.RegisterRequest;
import com.careertwin.api.dto.auth.UserSummaryResponse;
import com.careertwin.api.entity.User;
import com.careertwin.api.entity.enums.AuditActor;
import com.careertwin.api.exception.DuplicateResourceException;
import com.careertwin.api.exception.InvalidCredentialsException;
import com.careertwin.api.repository.UserRepository;
import com.careertwin.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .displayName(request.displayName())
                .build();
        user = userRepository.save(user);
        auditLogService.record(user.getId(), AuditActor.USER, "USER_REGISTERED", "User", user.getId(), null);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
        auditLogService.record(user.getId(), AuditActor.USER, "USER_LOGGED_IN", "User", user.getId(), null);
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        Instant expiresAt = jwtService.expirationFor(Instant.now());
        UserSummaryResponse summary = new UserSummaryResponse(user.getId(), user.getEmail(), user.getDisplayName());
        return new AuthResponse(token, expiresAt, summary);
    }
}
