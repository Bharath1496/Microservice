package com.dyashin.tokengenerator.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.dyashin.tokengenerator.repository.UserRepository;
import com.dyashin.tokengenerator.service.TokenGeneratorService;
import com.dyashin.tokengenerator.util.JwtUtilGateway;

import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {


    private final JwtUtilGateway jwtUtil;

    private final UserRepository userRepository;

    private final TokenGeneratorService service;

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("message", "Welcome to the login page!");
        return "login"; // maps to src/main/resources/templates/login.html
    }

    @PostMapping("/loginWithOtp")
    public String loginWithOtp(@RequestParam String email,
                               @RequestParam String password,
                               @RequestParam(required = false) Integer otp,
                               Model model) {

        // Step 1: Verify email/password
        boolean validCredentials = service.verifyEmail(email, password);
        if (!validCredentials) {
            model.addAttribute("message", "Invalid email or password");
            return "login"; // return HTML template
        }

        // Step 2: Check if OTP is provided
        if (otp == null) {
            // Generate OTP and send email
            int generatedOTP = jwtUtil.generateOTP();
            service.sendOTP(email, generatedOTP);
            model.addAttribute("message", "OTP sent to your email. Please enter it below.");
            return "login";
        }

        // Step 3: Verify OTP
        boolean validOtp = service.verifyOTP(email, otp);
        if (validOtp) {
            String token = jwtUtil.generateToken(email, "user");
            model.addAttribute("message", "Login successful! Token: " + token);
        } else {
            model.addAttribute("message", "Invalid or expired OTP");
        }

        return "login";
    }

}
