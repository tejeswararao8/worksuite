package com.platform.chat.search;

import com.platform.chat.dto.ChatDto;
import com.platform.chat.message.repository.MessageRepository;
import com.platform.chat.message.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class MessageSearchService {

    private final MessageRepository messageRepository;
    private final MessageService messageService;

    /**
     * Search messages within a conversation by keyword and optional date range.
     * Uses MongoDB regex index. Wire Elasticsearch here when available.
     */
    public Page<ChatDto.MessageResponse> search(
            String conversationId, String query,
            Instant from, Instant to,
            int page, int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (from != null && to != null) {
            return messageRepository
                .searchByContentAndDateRange(conversationId, query, from, to, pageable)
                .map(messageService::toResponse);
        }
        return messageRepository
            .searchByContent(conversationId, query, pageable)
            .map(messageService::toResponse);
    }

    /**
     * Global search across all conversations a user can access.
     * Searches by keyword only (no date filter) — extend with Elasticsearch for full-text ranking.
     */
    public Page<ChatDto.MessageResponse> globalSearch(
            String query, int page, int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return messageRepository
            .searchByContent(null, query, pageable)
            .map(messageService::toResponse);
    }
}
