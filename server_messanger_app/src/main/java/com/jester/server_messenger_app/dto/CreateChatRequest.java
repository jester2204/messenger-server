package com.jester.server_messenger_app.dto;

import lombok.Data;

@Data
public class CreateChatRequest {
    private String peerPhone;
    private String peerDisplayName;
}

