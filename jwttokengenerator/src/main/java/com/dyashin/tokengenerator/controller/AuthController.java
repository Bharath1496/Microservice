package com.dyashin.tokengenerator.controller;


import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.tokengenerator.repository.UserRepository;
import com.dyashin.tokengenerator.util.JwtUtilGateway;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtilGateway jwtUtil;
    private final UserRepository userRepository;

    public AuthController(JwtUtilGateway jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        return userRepository.findByEmail(username)
                .map(user -> {
                    if (user.getPassword().equals(password)) { // For production: hash the password!
                        List<String> roles = Arrays.asList(user.getRoles().split(","));
                        String token = jwtUtil.generateToken(username, roles);
                        return ResponseEntity.ok().body(token);
                    } else {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body("Invalid password");
                    }
                })
                .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User not found"));
    }
}
