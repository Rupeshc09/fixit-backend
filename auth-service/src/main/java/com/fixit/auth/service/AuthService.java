package com.fixit.auth.service;

import com.fixit.auth.dto.*;
import com.fixit.auth.entity.*;
import com.fixit.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public UserResponse register(RegisterRequest r) {
        String email = r.email().toLowerCase();
        if (users.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        if (users.existsByPhone(r.phone()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone already used");

        User u = new User();
        u.setFullName(r.fullName());
        u.setEmail(email);
        u.setPhone(r.phone());
        u.setPasswordHash(passwords.encode(r.password()));
        u.setRole(Role.CUSTOMER); // role hamesha server set karega
        return toResponse(users.save(u));
    }

    public LoginResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().toLowerCase())
                .filter(x -> passwords.matches(r.password(), x.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Wrong email or password"));

        var claims = JwtClaimsSet.builder()
                .subject(u.getUserId().toString())
                .claim("role", u.getRole().name())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResponse(token, u.getRole().name());
    }

    public UserResponse me(Long id) {
        return users.findById(id).map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getUserId(), u.getFullName(),
                u.getEmail(), u.getRole().name());
    }
}