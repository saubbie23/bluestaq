package com.example.demo.service;

import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import com.example.demo.exception.NoteNotFoundException;
import com.example.demo.model.Note;
import com.example.demo.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Business logic for user-scoped Note. Every lookup includes the user id, so a note
 * owned by another user is indistinguishable from a missing one.
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    @Transactional
    public NoteResponse create(String userId, NoteRequest request) {
        Instant now = Instant.now();
        Note note = Note.builder()
                .userId(userId)
                .title(request.getTitle())
                .content(request.getContent())
                .createdAt(now)
                .lastModifiedAt(now)
                .build();
        return toResponse(noteRepository.save(note));
    }

    @Transactional(readOnly = true)
    public NoteResponse get(String userId, Long id) {
        return toResponse(find(userId, id));
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> listAll(String userId) {
        return noteRepository.findByUserIdOrderByLastModifiedAtDesc(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NoteResponse update(String userId, Long id, NoteRequest request) {
        Note note = find(userId, id);
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setLastModifiedAt(Instant.now());
        return toResponse(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public void delete(String userId, Long id) {
        noteRepository.delete(find(userId, id));
    }

    private Note find(String userId, Long id) {
        return noteRepository.findByIdAndUserId(id, userId).orElseThrow(NoteNotFoundException::new);
    }

    private NoteResponse toResponse(Note note) {
        return NoteResponse.builder()
                .id(note.getId())
                .userId(note.getUserId())
                .title(note.getTitle())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .lastModifiedAt(note.getLastModifiedAt())
                .build();
    }
}
