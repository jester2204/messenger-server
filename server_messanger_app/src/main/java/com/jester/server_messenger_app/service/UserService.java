package com.jester.server_messenger_app.service;

import com.jester.server_messenger_app.model.User;
import com.jester.server_messenger_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    
    public User createOrUpdateUser(String phone, String displayName) {
        Optional<User> existingUser = userRepository.findByPhone(phone);
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.setDisplayName(displayName != null ? displayName : phone);
            user.setUpdatedAt(LocalDateTime.now());
            return userRepository.save(user);
        } else {
            User newUser = User.builder()
                    .phone(phone)
                    .displayName(displayName != null ? displayName : phone)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            return userRepository.save(newUser);
        }
    }
    
    public Optional<User> findByPhone(String phone) {
        return userRepository.findByPhone(phone);
    }
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public void deleteUser(String phone) {
        userRepository.findByPhone(phone).ifPresent(userRepository::delete);
    }
}

