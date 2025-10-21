package com.jester.server_messenger_app.dto;

import com.jester.server_messenger_app.model.Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDto {
    private String id;
    private String chatId;
    private String senderPhone;
    private String text;
    private String photoUrl;
    private LocalDateTime createdAt;
    
    public static MessageDto from(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .chatId(message.getChatId())
                .senderPhone(message.getSenderPhone())
                .text(message.getText())
                .photoUrl(message.getPhotoUrl())
                .createdAt(message.getCreatedAt())
                .build();
    }
}

