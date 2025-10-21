package com.jester.server_messenger_app.controller;

import com.jester.server_messenger_app.dto.AuthRequest;
import com.jester.server_messenger_app.dto.AuthResponse;
import com.jester.server_messenger_app.dto.VerifyOtpRequest;
import com.jester.server_messenger_app.model.User;
import com.jester.server_messenger_app.security.JwtUtil;
import com.jester.server_messenger_app.service.OtpService;
import com.jester.server_messenger_app.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final OtpService otpService;
    private final UserService userService;
    private final JwtUtil jwtUtil;
    
    @PostMapping("/send-code")
    public ResponseEntity<?> sendCode(@RequestBody AuthRequest request) {
        String phone = request.getPhone();
        log.info("Sending OTP to phone: {}", phone);
        
        String otp = otpService.generateAndSaveOtp(phone);
        
        // In production, send SMS here
        // For development, return the OTP in response
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "OTP sent successfully");
        response.put("otp", otp); // Remove this in production!
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verify")
    public ResponseEntity<?> verifyCode(@RequestBody VerifyOtpRequest request) {
        String phone = request.getPhone();
        String code = request.getCode();
        
        log.info("Verifying OTP for phone: {}", phone);
        
        boolean verified = otpService.verifyOtp(phone, code);
        
        if (!verified) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid or expired OTP");
            return ResponseEntity.badRequest().body(response);
        }
        
        // Create or update user
        User user = userService.createOrUpdateUser(phone, phone);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(phone);
        
        AuthResponse response = AuthResponse.builder()
                .token(token)
                .phone(user.getPhone())
                .displayName(user.getDisplayName())
                .build();
        
        return ResponseEntity.ok(response);
    }
}

