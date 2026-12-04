package com.example.demo.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponse {

    private Long id;
    private String userId;
    private String title;
    private String content;
    private Instant createdAt;
    private Instant lastModifiedAt;
}
