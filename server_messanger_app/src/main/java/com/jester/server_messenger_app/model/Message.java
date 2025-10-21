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
@Document(collection = "messages")
public class Message {
    @Id
    private String id;
    
    @Indexed
    private String chatId;
    
    private String senderPhone;
    private String text;
    private String photoUrl; // MinIO URL
    
    @Indexed
    private LocalDateTime createdAt;
}

