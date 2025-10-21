package com.jester.server_messenger_app.repository;

import com.jester.server_messenger_app.model.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {
    List<Message> findByChatIdOrderByCreatedAtDesc(String chatId, Pageable pageable);
    List<Message> findByChatIdAndCreatedAtBeforeOrderByCreatedAtDesc(String chatId, LocalDateTime before, Pageable pageable);
    void deleteByChatId(String chatId);
}

