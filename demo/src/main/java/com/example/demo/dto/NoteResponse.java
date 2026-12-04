package com.example.demo.dto;

import java.time.Instant;
import lombok.Builder;

@Builder
public record NoteResponse(
        Long id,
        String userId,
        String title,
        String content,
        Instant createdAt,
        Instant lastModifiedAt) {
}
