package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

@Builder
public record NoteRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 10000) String content,
        @Size(max = 10) List<@NotBlank @Size(min = 1, max = 30) String> tags) {
}
