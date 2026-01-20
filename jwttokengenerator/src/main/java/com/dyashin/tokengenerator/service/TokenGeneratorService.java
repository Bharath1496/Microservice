package com.dyashin.tokengenerator.service;

import java.time.LocalDateTime;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.dyashin.tokengenerator.entity.OTPStore;
import com.dyashin.tokengenerator.entity.User;
import com.dyashin.tokengenerator.repository.OTPStoreRepository;
import com.dyashin.tokengenerator.repository.UserRepository;

@Service
public class TokenGeneratorService {

    private static final Logger logger = Logger.getLogger(TokenGeneratorService.class.getName());

    private final UserRepository repository;
    private final JavaMailSender mailSender;
    private final OTPStoreRepository otpRepository;

    @Autowired
    public TokenGeneratorService(UserRepository repository, JavaMailSender mailSender, OTPStoreRepository otpRepository) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.otpRepository = otpRepository;
    }

    public Boolean verifyEmail(String email, String password) {
        logger.info("Verifying email: " + email);

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email not found: " + email));

        if (user.getPassword().equals(password)) {
            logger.info("Email and password verified successfully for: " + email);
            return true;
        } else {
            logger.warning("Password mismatch for email: " + email);
            return false;
        }
    }

    public void sendOTP(String email, int OTP) {
        logger.info("Preparing to send OTP to: " + email);

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom("ullasprabhakar22@gmail.com");
            mail.setTo(email);
            mail.setSubject("OTP FOR LOGIN");
            mail.setText("Use this OTP within 5 minutes. After that, it will be invalid: " + OTP);

            mailSender.send(mail);
            logger.info("Mail sent successfully to: " + email);
        } catch (Exception e) {
            logger.severe("Failed to send mail to " + email + ": " + e.getMessage());
            throw new RuntimeException("Error sending OTP mail", e);
        }

        LocalDateTime expirationTime = LocalDateTime.now().plusMinutes(5);
        OTPStore store = new OTPStore();
        store.setEmail(email);
        store.setOTP(OTP);
        store.setTime(expirationTime);

        otpRepository.save(store);
        logger.info("OTP stored successfully in database for: " + email);
    }

    public Boolean verifyOTP(String email, int OTP) {
        logger.info("Verifying OTP for: " + email);

        OTPStore store = otpRepository.findByEmail(email);
        if (store == null) {
            logger.warning("No OTP record found for email: " + email);
            return false;
        }

        if (LocalDateTime.now().isAfter(store.getTime())) {
            logger.warning("OTP expired for email: " + email);
            return false;
        }

        if (store.getOTP() == OTP) {
            logger.info("OTP verified successfully for: " + email);
            return true;
        } else {
            logger.warning("Invalid OTP entered for email: " + email);
            return false;
        }
    }
}
