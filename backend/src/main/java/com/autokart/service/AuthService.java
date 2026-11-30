package com.autokart.service;

import com.autokart.dto.LoginRequest;
import com.autokart.dto.LoginResult;
import com.autokart.dto.RegisterRequest;
import com.autokart.dto.UserResponse;
import com.autokart.entity.User;
import com.autokart.enums.Role;
import com.autokart.exception.BadRequestException;
import com.autokart.exception.ConflictException;
import com.autokart.exception.NotFoundException;
import com.autokart.exception.UnauthorizedException;
import com.autokart.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        if (!request.password().equals(request.cpassword())) {
            throw new BadRequestException("Passwords do not match.");
        }
        if (!Boolean.TRUE.equals(request.terms())) {
            throw new BadRequestException("You must accept the Terms & Conditions.");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already registered.");
        }

        User user = new User(
                request.fname().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.pno(),
                request.city().trim(),
                request.address().trim(),
                Role.USER
        );
        return UserResponse.from(userRepository.save(user));
    }

    public LoginResult login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (AuthenticationException exception) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
        return new LoginResult(jwtService.createToken(user.getEmail()), UserResponse.from(user));
    }

    public UserResponse currentUser(String email) {
        return UserResponse.from(findUser(email));
    }

    public long getTokenExpirationMs() {
        return jwtService.getExpirationMs();
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }
}
