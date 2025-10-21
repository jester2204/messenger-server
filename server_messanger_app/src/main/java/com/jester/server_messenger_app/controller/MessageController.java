package com.jester.server_messenger_app.controller;

import com.jester.server_messenger_app.dto.MessageDto;
import com.jester.server_messenger_app.dto.SendMessageRequest;
import com.jester.server_messenger_app.model.Message;
import com.jester.server_messenger_app.service.MessageService;
import com.jester.server_messenger_app.service.MinioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    private final MinioService minioService;
    private final SimpMessagingTemplate messagingTemplate;
    
    @GetMapping("/{chatId}")
    public ResponseEntity<List<MessageDto>> getChatMessages(
            @PathVariable String chatId,
            @RequestParam(defaultValue = "50") int limit
    ) {
        List<Message> messages = messageService.getChatMessages(chatId, limit);
        List<MessageDto> dtos = messages.stream()
                .map(MessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @GetMapping("/{chatId}/before")
    public ResponseEntity<List<MessageDto>> getMessagesBefore(
            @PathVariable String chatId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime before,
            @RequestParam(defaultValue = "20") int limit
    ) {
        List<Message> messages = messageService.getMessagesBefore(chatId, before, limit);
        List<MessageDto> dtos = messages.stream()
                .map(MessageDto::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    @PostMapping
    public ResponseEntity<MessageDto> sendMessage(
            @RequestBody SendMessageRequest request,
            Authentication authentication
    ) {
        String senderPhone = authentication.getName();
        
        Message message = messageService.sendMessage(
                request.getChatId(),
                senderPhone,
                request.getText(),
                null
        );
        
        MessageDto dto = MessageDto.from(message);
        
        // Send via WebSocket
        messagingTemplate.convertAndSend("/topic/chat/" + request.getChatId(), dto);
        
        return ResponseEntity.ok(dto);
    }
    
    @PostMapping("/with-image")
    public ResponseEntity<MessageDto> sendMessageWithImage(
            @RequestParam("chatId") String chatId,
            @RequestParam(value = "text", required = false) String text,
            @RequestParam("image") MultipartFile image,
            Authentication authentication
    ) {
        try {
            String senderPhone = authentication.getName();
            
            // Upload image to MinIO
            String imageUrl = minioService.uploadImage(image);
            
            Message message = messageService.sendMessage(
                    chatId,
                    senderPhone,
                    text != null ? text : "",
                    imageUrl
            );
            
            MessageDto dto = MessageDto.from(message);
            
            // Send via WebSocket
            messagingTemplate.convertAndSend("/topic/chat/" + chatId, dto);
            
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

