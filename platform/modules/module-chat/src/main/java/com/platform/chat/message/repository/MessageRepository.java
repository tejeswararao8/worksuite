package com.platform.chat.message.repository;

import com.platform.chat.message.model.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MessageRepository extends MongoRepository<Message, String> {

    Page<Message> findByConversationIdAndDeletedForEveryoneFalseOrderByCreatedAtAsc(
        String conversationId, Pageable pageable);

    List<Message> findByConversationIdAndPinnedTrue(String conversationId);

    List<Message> findByThreadId(String threadId);

    // Full-text search within a conversation
    @Query("{ 'conversationId': ?0, 'content': { $regex: ?1, $options: 'i' }, 'deletedForEveryone': false }")
    Page<Message> searchByContent(String conversationId, String query, Pageable pageable);

    // Search with date range
    @Query("{ 'conversationId': ?0, 'content': { $regex: ?1, $options: 'i' }, 'createdAt': { $gte: ?2, $lte: ?3 }, 'deletedForEveryone': false }")
    Page<Message> searchByContentAndDateRange(String conversationId, String query, Instant from, Instant to, Pageable pageable);

    // Search by sender
    @Query("{ 'conversationId': ?0, 'senderId': ?1, 'deletedForEveryone': false }")
    Page<Message> findBySender(String conversationId, UUID senderId, Pageable pageable);
}
