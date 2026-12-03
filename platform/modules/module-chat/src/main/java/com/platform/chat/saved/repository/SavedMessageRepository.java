package com.platform.chat.saved.repository;

import com.platform.chat.saved.model.SavedMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavedMessageRepository extends MongoRepository<SavedMessage, String> {

    List<SavedMessage> findByUserIdOrderBySavedAtDesc(UUID userId);

    Optional<SavedMessage> findByUserIdAndMessageId(UUID userId, String messageId);

    void deleteByUserIdAndMessageId(UUID userId, String messageId);

    boolean existsByUserIdAndMessageId(UUID userId, String messageId);
}
