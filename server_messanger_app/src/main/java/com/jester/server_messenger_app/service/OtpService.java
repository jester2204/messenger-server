package com.jester.server_messenger_app.service;

import com.jester.server_messenger_app.model.OtpCode;
import com.jester.server_messenger_app.repository.OtpCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {
    
    private final OtpCodeRepository otpCodeRepository;
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRATION_MINUTES = 5;
    
    public String generateAndSaveOtp(String phone) {
        // Generate 6-digit OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        
        // Save to database
        OtpCode otpCode = OtpCode.builder()
                .phone(phone)
                .code(otp)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES))
                .used(false)
                .build();
        
        // Delete old OTP for this phone
        otpCodeRepository.findByPhoneAndUsedFalse(phone)
                .ifPresent(otpCodeRepository::delete);
        
        otpCodeRepository.save(otpCode);
        
        log.info("Generated OTP for phone {}: {}", phone, otp);
        
        // In production, you would send SMS here
        // For now, just log it
        return otp;
    }
    
    public boolean verifyOtp(String phone, String code) {
        return otpCodeRepository.findByPhoneAndUsedFalse(phone)
                .map(otpCode -> {
                    if (otpCode.getCode().equals(code) && 
                        LocalDateTime.now().isBefore(otpCode.getExpiresAt())) {
                        otpCode.setUsed(true);
                        otpCodeRepository.save(otpCode);
                        return true;
                    }
                    return false;
                })
                .orElse(false);
    }
}

