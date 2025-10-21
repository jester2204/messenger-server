package com.jester.server_messenger_app.service;

import com.jester.server_messenger_app.model.Chat;
import com.jester.server_messenger_app.model.User;
import com.jester.server_messenger_app.repository.ChatRepository;
import com.jester.server_messenger_app.repository.MessageRepository;
import com.jester.server_messenger_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {
    
    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;
    
    public List<Chat> getUserChats(String phone) {
        List<Chat> chats = chatRepository.findByParticipantsPhonesContaining(phone);
        
        // Sort by last message time
        chats.sort((a, b) -> {
            if (a.getLastMessageAt() == null) return 1;
            if (b.getLastMessageAt() == null) return -1;
            return b.getLastMessageAt().compareTo(a.getLastMessageAt());
        });
        
        return chats;
    }
    
    public Optional<Chat> getChat(String chatId) {
        return chatRepository.findById(chatId);
    }
    
    public Chat createDirectChat(String phone1, String phone2, String peerDisplayName) {
        // Check if chat already exists
        Optional<Chat> existingChat = findDirectChat(phone1, phone2);
        if (existingChat.isPresent()) {
            return existingChat.get();
        }
        
        // Get user display names
        String user1DisplayName = userRepository.findByPhone(phone1)
                .map(User::getDisplayName)
                .orElse(phone1);
        
        String user2DisplayName = peerDisplayName != null ? peerDisplayName : 
                userRepository.findByPhone(phone2)
                        .map(User::getDisplayName)
                        .orElse(phone2);
        
        // Create chat ID from sorted phone numbers
        List<String> sortedPhones = Arrays.asList(phone1, phone2);
        Collections.sort(sortedPhones);
        String chatId = sortedPhones.stream().collect(Collectors.joining("_"));
        
        // Create title map
        Map<String, String> titleMap = new HashMap<>();
        titleMap.put(phone1, user2DisplayName);
        titleMap.put(phone2, user1DisplayName);
        
        // Create unread map
        Map<String, Integer> unread = new HashMap<>();
        unread.put(phone1, 0);
        unread.put(phone2, 0);
        
        Chat chat = Chat.builder()
                .id(chatId)
                .participantsPhones(Arrays.asList(phone1, phone2))
                .titleMapByPhone(titleMap)
                .unread(unread)
                .lastMessage("")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return chatRepository.save(chat);
    }
    
    public Optional<Chat> findDirectChat(String phone1, String phone2) {
        List<String> sortedPhones = Arrays.asList(phone1, phone2);
        Collections.sort(sortedPhones);
        String chatId = sortedPhones.stream().collect(Collectors.joining("_"));
        
        return chatRepository.findById(chatId);
    }
    
    public void updateChatLastMessage(String chatId, String lastMessage, String senderPhone) {
        chatRepository.findById(chatId).ifPresent(chat -> {
            chat.setLastMessage(lastMessage);
            chat.setLastMessageAt(LocalDateTime.now());
            chat.setUpdatedAt(LocalDateTime.now());
            
            // Increment unread for other participants
            Map<String, Integer> unread = chat.getUnread();
            for (String participant : chat.getParticipantsPhones()) {
                if (participant.equals(senderPhone)) {
                    unread.put(participant, 0);
                } else {
                    unread.put(participant, unread.getOrDefault(participant, 0) + 1);
                }
            }
            chat.setUnread(unread);
            
            chatRepository.save(chat);
        });
    }
    
    public void markChatAsRead(String chatId, String phone) {
        chatRepository.findById(chatId).ifPresent(chat -> {
            Map<String, Integer> unread = chat.getUnread();
            unread.put(phone, 0);
            chat.setUnread(unread);
            chatRepository.save(chat);
        });
    }
    
    @Transactional
    public void deleteChat(String chatId) {
        messageRepository.deleteByChatId(chatId);
        chatRepository.deleteById(chatId);
    }
}

