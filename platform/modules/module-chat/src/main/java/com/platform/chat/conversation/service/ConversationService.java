package com.platform.chat.conversation.service;

import com.platform.chat.conversation.model.Conversation;
import com.platform.chat.conversation.model.Conversation.ConversationMember;
import com.platform.chat.conversation.model.Conversation.ConversationType;
import com.platform.chat.conversation.repository.ConversationRepository;
import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.service.MessageService;
import com.platform.chat.presence.service.PresenceService;
import com.platform.tenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final PresenceService presenceService;
    private MessageService messageService;  // set via setter to avoid circular dependency

    public void setMessageService(MessageService messageService) {
        this.messageService = messageService;
    }

    public List<ChatDto.ConversationResponse> getMyConversations(UUID userId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());
        return conversationRepository.findByCompanyIdAndMemberUserId(companyId, userId)
            .stream()
            .map(c -> toResponse(c, userId))
            .collect(Collectors.toList());
    }

    public ChatDto.ConversationResponse createDirect(UUID currentUserId, String currentUserName,
                                                      String currentUserEmail, UUID targetUserId) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        // Return existing if already exists
        return conversationRepository.findDirectConversation(companyId, currentUserId, targetUserId)
            .map(c -> toResponse(c, currentUserId))
            .orElseGet(() -> {
                Conversation conv = Conversation.builder()
                    .companyId(companyId)
                    .type(ConversationType.DIRECT)
                    .members(List.of(
                        ConversationMember.builder().userId(currentUserId)
                            .name(currentUserName).email(currentUserEmail).joinedAt(Instant.now()).build(),
                        ConversationMember.builder().userId(targetUserId).joinedAt(Instant.now()).build()
                    ))
                    .adminIds(List.of(currentUserId))
                    .build();
                return toResponse(conversationRepository.save(conv), currentUserId);
            });
    }

    public ChatDto.ConversationResponse createGroup(UUID currentUserId, String currentUserName,
                                                     String currentUserEmail,
                                                     ChatDto.CreateGroupRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        List<ConversationMember> members = new ArrayList<>();
        members.add(ConversationMember.builder().userId(currentUserId)
            .name(currentUserName).email(currentUserEmail).joinedAt(Instant.now()).build());
        request.getMemberIds().forEach(id ->
            members.add(ConversationMember.builder().userId(id).joinedAt(Instant.now()).build()));

        Conversation conv = Conversation.builder()
            .companyId(companyId)
            .type(ConversationType.GROUP)
            .name(request.getName())
            .members(members)
            .adminIds(List.of(currentUserId))
            .build();

        return toResponse(conversationRepository.save(conv), currentUserId);
    }

    public ChatDto.ConversationResponse createChannel(UUID currentUserId,
                                                       ChatDto.CreateChannelRequest request) {
        UUID companyId = UUID.fromString(TenantContext.requireTenantId());

        List<ConversationMember> members = new ArrayList<>();
        members.add(ConversationMember.builder().userId(currentUserId).joinedAt(Instant.now()).build());
        if (request.getMemberIds() != null) {
            request.getMemberIds().forEach(id ->
                members.add(ConversationMember.builder().userId(id).joinedAt(Instant.now()).build()));
        }

        Conversation conv = Conversation.builder()
            .companyId(companyId)
            .type(ConversationType.CHANNEL)
            .name(request.getName())
            .isPrivate(request.isPrivate())
            .members(members)
            .adminIds(List.of(currentUserId))
            .build();

        return toResponse(conversationRepository.save(conv), currentUserId);
    }

    public ChatDto.ConversationResponse updateGroup(String conversationId, UUID currentUserId,
                                                     ChatDto.UpdateGroupRequest request) {
        Conversation conv = getAndValidateMember(conversationId, currentUserId);
        if (request.getName() != null) conv.setName(request.getName());
        if (request.getIconUrl() != null) conv.setIconUrl(request.getIconUrl());
        return toResponse(conversationRepository.save(conv), currentUserId);
    }

    public void addMembers(String conversationId, UUID currentUserId, List<UUID> memberIds) {
        Conversation conv = getAndValidateAdmin(conversationId, currentUserId);
        List<ConversationMember> members = new ArrayList<>(conv.getMembers());
        memberIds.forEach(id -> {
            boolean exists = members.stream().anyMatch(m -> m.getUserId().equals(id));
            if (!exists) {
                members.add(ConversationMember.builder().userId(id).joinedAt(Instant.now()).build());
            }
        });
        conv.setMembers(members);
        conversationRepository.save(conv);
    }

    public void removeMember(String conversationId, UUID currentUserId, UUID targetUserId) {
        Conversation conv = getAndValidateAdmin(conversationId, currentUserId);
        conv.setMembers(conv.getMembers().stream()
            .filter(m -> !m.getUserId().equals(targetUserId))
            .collect(Collectors.toList()));
        conversationRepository.save(conv);
    }

    public void leaveGroup(String conversationId, UUID currentUserId) {
        Conversation conv = getAndValidateMember(conversationId, currentUserId);
        conv.setMembers(conv.getMembers().stream()
            .filter(m -> !m.getUserId().equals(currentUserId))
            .collect(Collectors.toList()));
        conversationRepository.save(conv);
    }

    public List<UUID> getNonMutedMemberIds(String conversationId) {
        return conversationRepository.findById(conversationId)
            .map(conv -> conv.getMembers().stream()
                .filter(m -> !m.isNotificationsMuted())
                .map(Conversation.ConversationMember::getUserId)
                .collect(Collectors.toList()))
            .orElse(List.of());
    }

    public Conversation getById(String conversationId) {
        return conversationRepository.findById(conversationId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found: " + conversationId));
    }

    public void updateLastMessage(String conversationId, String content) {
        conversationRepository.findById(conversationId).ifPresent(conv -> {
            conv.setLastMessage(content);
            conv.setLastMessageAt(Instant.now());
            conversationRepository.save(conv);
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Conversation getAndValidateMember(String conversationId, UUID userId) {
        Conversation conv = getById(conversationId);
        boolean isMember = conv.getMembers().stream().anyMatch(m -> m.getUserId().equals(userId));
        if (!isMember) throw new IllegalStateException("Not a member of this conversation");
        return conv;
    }

    private Conversation getAndValidateAdmin(String conversationId, UUID userId) {
        Conversation conv = getById(conversationId);
        if (conv.getAdminIds() == null || !conv.getAdminIds().contains(userId)) {
            throw new IllegalStateException("Not an admin of this conversation");
        }
        return conv;
    }

    private ChatDto.ConversationResponse toResponse(Conversation conv, UUID currentUserId) {
        UUID otherUserId = null;
        if (conv.getType() == ConversationType.DIRECT) {
            otherUserId = conv.getMembers().stream()
                .map(ConversationMember::getUserId)
                .filter(id -> !id.equals(currentUserId))
                .findFirst().orElse(null);
        }

        List<ChatDto.MemberInfo> memberInfos = conv.getMembers().stream()
            .map(m -> ChatDto.MemberInfo.builder()
                .userId(m.getUserId())
                .name(m.getName())
                .email(m.getEmail())
                .status(presenceService.getStatus(m.getUserId()))
                .build())
            .collect(Collectors.toList());

        // For DIRECT, use the other user's name as conversation name
        String name = conv.getName();
        if (conv.getType() == ConversationType.DIRECT && otherUserId != null) {
            final UUID otherId = otherUserId;
            name = memberInfos.stream()
                .filter(m -> m.getUserId().equals(otherId))
                .map(ChatDto.MemberInfo::getName)
                .findFirst().orElse("Unknown");
        }

        return ChatDto.ConversationResponse.builder()
            .id(conv.getId())
            .type(conv.getType())
            .name(name)
            .iconUrl(conv.getIconUrl())
            .otherUserId(otherUserId)
            .memberCount(conv.getMembers().size())
            .members(memberInfos)
            .adminIds(conv.getAdminIds())
            .isPrivate(conv.isPrivate())
            .lastMessage(conv.getLastMessage())
            .lastMessageAt(conv.getLastMessageAt())
            .unreadCount(messageService != null
                ? (int) messageService.countUnread(conv.getId(), currentUserId) : 0)
            .createdAt(conv.getCreatedAt())
            .build();
    }
}
