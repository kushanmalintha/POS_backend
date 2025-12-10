package com.example.pos.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.pos.repository.UserRepository;
import com.example.pos.security.JwtProvider;
import com.example.pos.dto.*;
import com.example.pos.model.User;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          JwtProvider jwtProvider,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
        this.passwordEncoder = passwordEncoder;
    }

    // LOGIN
    @PostMapping("/login")
    public AuthResponseDto login(@RequestBody AuthRequestDto request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtProvider.generateToken(user.getUsername());
        return new AuthResponseDto(token);
    }

    // SIGNUP
    @PostMapping("/signup")
    public AuthResponseDto signup(@RequestBody SignupRequestDto signup) {

        if (userRepository.findByUsername(signup.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(signup.getUsername());
        user.setPassword(passwordEncoder.encode(signup.getPassword()));

        if (signup.getRole() != null && !signup.getRole().isBlank()) {
            user.setRole(signup.getRole());
        } else {
            user.setRole("STAFF"); // default role
        }

        userRepository.save(user);

        String token = jwtProvider.generateToken(user.getUsername());
        return new AuthResponseDto(token);
    }
}
