package com.example.demo.dto;

import java.time.Instant;
import java.util.List;
import lombok.Builder;

@Builder
public record NoteResponse(
        Long id,
        String userId,
        String title,
        String content,
        List<String> tags,
        Instant createdAt,
        Instant lastModifiedAt) {
}
