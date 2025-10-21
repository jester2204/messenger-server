package com.jester.server_messenger_app.service;

import com.jester.server_messenger_app.model.Message;
import com.jester.server_messenger_app.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {
    
    private final MessageRepository messageRepository;
    private final ChatService chatService;
    
    public List<Message> getChatMessages(String chatId, int limit) {
        List<Message> messages = messageRepository.findByChatIdOrderByCreatedAtDesc(
                chatId, 
                PageRequest.of(0, limit)
        );
        Collections.reverse(messages);
        return messages;
    }
    
    public List<Message> getMessagesBefore(String chatId, LocalDateTime before, int limit) {
        List<Message> messages = messageRepository.findByChatIdAndCreatedAtBeforeOrderByCreatedAtDesc(
                chatId, 
                before,
                PageRequest.of(0, limit)
        );
        Collections.reverse(messages);
        return messages;
    }
    
    public Message sendMessage(String chatId, String senderPhone, String text, String photoUrl) {
        Message message = Message.builder()
                .chatId(chatId)
                .senderPhone(senderPhone)
                .text(text != null ? text : "")
                .photoUrl(photoUrl)
                .createdAt(LocalDateTime.now())
                .build();
        
        message = messageRepository.save(message);
        
        // Update chat's last message
        String lastMessageText = text != null && !text.isEmpty() ? text : "📷 Фото";
        chatService.updateChatLastMessage(chatId, lastMessageText, senderPhone);
        
        return message;
    }
}

