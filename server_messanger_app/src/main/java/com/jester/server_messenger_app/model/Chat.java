package com.jester.server_messenger_app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "chats")
public class Chat {
    @Id
    private String id;
    
    @Indexed
    private List<String> participantsPhones = new ArrayList<>();
    
    private Map<String, String> titleMapByPhone = new HashMap<>();
    private Map<String, Integer> unread = new HashMap<>();
    
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

