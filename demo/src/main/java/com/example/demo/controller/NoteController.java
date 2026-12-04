package com.example.demo.controller;

import com.example.demo.NoteService;
import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** REST endpoints for user-scoped notes. No authentication is performed. */
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/notes")
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteResponse> create(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @Valid @RequestBody NoteRequest request) {
        NoteResponse created = noteService.create(userId, request);
        URI location = URI.create("/api/users/" + userId + "/notes/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public NoteResponse get(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id) {
        return noteService.get(userId, id);
    }

    @GetMapping
    public Page<NoteResponse> list(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return noteService.list(userId, q, tag, PageRequest.of(page, size));
    }

    @PutMapping("/{id}")
    public NoteResponse update(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest request) {
        return noteService.update(userId, id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @NotBlank @Size(max = 64) String userId,
            @PathVariable Long id) {
        noteService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
