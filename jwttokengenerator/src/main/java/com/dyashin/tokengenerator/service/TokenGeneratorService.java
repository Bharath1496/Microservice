package com.dyashin.tokengenerator.service;

import com.dyashin.tokengenerator.dto.OTPEntry;
import com.dyashin.tokengenerator.entity.User;
import com.dyashin.tokengenerator.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class TokenGeneratorService {

    private final UserRepository repository;
    private final JavaMailSender mailSender;

    private static final Logger logger = Logger.getLogger(TokenGeneratorService.class.getName());



    // Thread-safe cache
    private final Map<String, OTPEntry> otpCache = new ConcurrentHashMap<>();

    // ------------------ Email Verification ------------------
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

    // ------------------ Send OTP ------------------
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

        // Store OTP in cache with 5-minute expiry
        otpCache.put(email, new OTPEntry(OTP, LocalDateTime.now().plusMinutes(5)));
        logger.info("OTP stored in cache for: " + email);
    }

    // ------------------ Verify OTP ------------------
    public Boolean verifyOTP(String email, int OTP) {
        OTPEntry entry = otpCache.get(email);

        if (entry == null) {
            logger.warning("No OTP found or OTP expired for: " + email);
            return false;
        }

        if (LocalDateTime.now().isAfter(entry.getTime())) {
            logger.warning("OTP expired for: " + email);
            otpCache.remove(email);
            return false;
        }

        if (entry.getOTP() == OTP) {
            logger.info("OTP verified successfully for: " + email);
            otpCache.remove(email); // remove after successful verification
            return true;
        } else {
            logger.warning("Invalid OTP entered for: " + email);
            return false;
        }
    }


    // run every minute to remove expired OTPs
    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredOTPs() {
        otpCache.values().removeIf(otpEntry -> otpEntry.getTime().isBefore(LocalDateTime.now()));
    }

}
