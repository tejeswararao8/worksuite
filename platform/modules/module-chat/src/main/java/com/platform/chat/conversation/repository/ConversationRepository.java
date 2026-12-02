package com.platform.chat.conversation.repository;

import com.platform.chat.conversation.model.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends MongoRepository<Conversation, String> {

    @Query("{ 'companyId': ?0, 'members.userId': ?1, 'isActive': true }")
    List<Conversation> findByCompanyIdAndMemberUserId(UUID companyId, UUID userId);

    @Query("{ 'companyId': ?0, 'type': 'DIRECT', 'members.userId': { $all: [?1, ?2] }, 'isActive': true }")
    Optional<Conversation> findDirectConversation(UUID companyId, UUID userId1, UUID userId2);

    @Query("{ 'companyId': ?0, 'type': 'CHANNEL', 'isActive': true }")
    List<Conversation> findChannelsByCompanyId(UUID companyId);
}
