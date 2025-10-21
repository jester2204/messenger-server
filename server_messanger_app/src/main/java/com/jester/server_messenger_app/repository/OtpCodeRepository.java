package com.jester.server_messenger_app.repository;

import com.jester.server_messenger_app.model.OtpCode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OtpCodeRepository extends MongoRepository<OtpCode, String> {
    Optional<OtpCode> findByPhoneAndUsedFalse(String phone);
}

