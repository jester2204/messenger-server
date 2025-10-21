package com.jester.server_messenger_app.dto;

import lombok.Data;

@Data
public class VerifyOtpRequest {
    private String phone;
    private String code;
}

