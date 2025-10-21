package com.jester.server_messenger_app.dto;

import lombok.Data;

@Data
public class SendMessageRequest {
    private String chatId;
    private String text;
}

