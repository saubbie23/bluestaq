package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record NoteRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 10000) String content) {
}
