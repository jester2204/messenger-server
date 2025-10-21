package com.jester.server_messenger_app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "otp_codes")
public class OtpCode {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String phone;
    
    private String code;
    
    @Indexed(expireAfterSeconds = 300) // Auto-delete after 5 minutes
    private LocalDateTime createdAt;
    
    private LocalDateTime expiresAt;
    private boolean used;
}

