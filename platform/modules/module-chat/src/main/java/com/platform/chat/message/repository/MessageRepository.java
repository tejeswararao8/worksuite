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

    // Full-text search within a conversation (pass null conversationId for global search)
    @Query("{ $and: [ { $or: [ { 'conversationId': ?0 }, { $expr: { $eq: [?0, null] } } ] }, { 'content': { $regex: ?1, $options: 'i' } }, { 'deletedForEveryone': false } ] }")
    Page<Message> searchByContent(String conversationId, String query, Pageable pageable);

    // Search with date range
    @Query("{ 'conversationId': ?0, 'content': { $regex: ?1, $options: 'i' }, 'createdAt': { $gte: ?2, $lte: ?3 }, 'deletedForEveryone': false }")
    Page<Message> searchByContentAndDateRange(String conversationId, String query, Instant from, Instant to, Pageable pageable);

    // Search by sender
    @Query("{ 'conversationId': ?0, 'senderId': ?1, 'deletedForEveryone': false }")
    Page<Message> findBySender(String conversationId, UUID senderId, Pageable pageable);

    // Count messages not yet read by a specific user (excluding their own)
    @Query("{ 'conversationId': ?0, 'senderId': { $ne: ?1 }, 'deletedForEveryone': false, 'readBy.userId': { $ne: ?1 } }")
    long countUnreadForUser(String conversationId, UUID userId);

    // Find scheduled messages due for dispatch
    @Query("{ 'scheduledAt': { $ne: null, $lte: ?0 }, 'status': 'SENT' }")
    List<Message> findDueScheduledMessages(Instant now);
}
