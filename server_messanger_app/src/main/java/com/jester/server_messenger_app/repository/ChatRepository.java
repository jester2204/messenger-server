package com.jester.server_messenger_app.repository;

import com.jester.server_messenger_app.model.Chat;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRepository extends MongoRepository<Chat, String> {
    List<Chat> findByParticipantsPhonesContaining(String phone);
    Optional<Chat> findByParticipantsPhonesContainsAndParticipantsPhonesContains(String phone1, String phone2);
}

