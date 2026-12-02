package com.ticketbook.service;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.exception.ApiException;
import com.ticketbook.model.Role;
import com.ticketbook.model.User;
import com.ticketbook.repo.UserRepository;
import com.ticketbook.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthRes register(RegisterReq r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        User u = new User();
        u.setName(r.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(r.password()));
        u.setRole(Role.USER);
        users.save(u);
        return toRes(u);
    }

    public AuthRes login(LoginReq r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return toRes(u);
    }

    private AuthRes toRes(User u) {
        return new AuthRes(jwt.generate(u), u.getName(), u.getEmail(), u.getRole().name());
    }
}
