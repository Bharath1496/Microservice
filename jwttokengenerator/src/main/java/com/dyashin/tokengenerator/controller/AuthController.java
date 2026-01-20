package com.dyashin.tokengenerator.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.tokengenerator.repository.UserRepository;
import com.dyashin.tokengenerator.service.TokenGeneratorService;
import com.dyashin.tokengenerator.util.JwtUtilGateway;

import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
public class AuthController {

	@Autowired
    private  JwtUtilGateway jwtUtil;
	@Autowired
    private  UserRepository userRepository;
	@Autowired
    private  TokenGeneratorService service;

    @PostMapping("/login")
    public ResponseEntity<String> getOTP(@RequestParam String email, @RequestParam String password) {
        Boolean verify = service.verifyEmail(email, password);
        int OTP = 0;
        if (verify) {
            OTP = jwtUtil.generateOTP();
        }
        if (OTP != 0) {
            service.sendOTP(email, OTP);
            return ResponseEntity.ok("please enter the OTP");
        }
        return ResponseEntity.badRequest().body("cannot generate OTP EMAIL is not registered"); 
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestParam int OTP,@RequestParam String email) {
        Boolean verify = service.verifyOTP(email, OTP);
        String token = null;
        if (verify) {
            token = jwtUtil.generateToken(email, "user");
            return ResponseEntity.ok(token);
        }
        return ResponseEntity.badRequest().body("OTP VERIFICATION FAILED");
    }
}
