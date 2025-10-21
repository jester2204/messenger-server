package com.jester.server_messenger_app.controller;

import com.jester.server_messenger_app.dto.CreateChatRequest;
import com.jester.server_messenger_app.model.Chat;
import com.jester.server_messenger_app.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {
    
    private final ChatService chatService;
    
    @GetMapping
    public ResponseEntity<List<Chat>> getUserChats(Authentication authentication) {
        String phone = authentication.getName();
        List<Chat> chats = chatService.getUserChats(phone);
        return ResponseEntity.ok(chats);
    }
    
    @GetMapping("/{chatId}")
    public ResponseEntity<Chat> getChat(@PathVariable String chatId) {
        return chatService.getChat(chatId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Chat> createChat(
            @RequestBody CreateChatRequest request,
            Authentication authentication
    ) {
        String myPhone = authentication.getName();
        Chat chat = chatService.createDirectChat(
                myPhone, 
                request.getPeerPhone(), 
                request.getPeerDisplayName()
        );
        return ResponseEntity.ok(chat);
    }
    
    @PostMapping("/{chatId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable String chatId,
            Authentication authentication
    ) {
        String phone = authentication.getName();
        chatService.markChatAsRead(chatId, phone);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> deleteChat(@PathVariable String chatId) {
        chatService.deleteChat(chatId);
        return ResponseEntity.ok().build();
    }
}

