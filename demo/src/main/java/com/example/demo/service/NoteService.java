package com.example.demo.service;

import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import com.example.demo.exception.NoteNotFoundException;
import com.example.demo.model.Note;
import com.example.demo.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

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
                .title(request.title())
                .content(request.content())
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
    public Page<NoteResponse> list(String userId, String q, Pageable pageable) {
        String likeQ = buildLikePattern(q);
        // Always order newest first; ignore any sort on the incoming pageable.
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Order.desc("lastModifiedAt"), Sort.Order.desc("id")));
        return noteRepository.search(userId, likeQ, sorted).map(this::toResponse);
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
        note.setTitle(request.title());
        note.setContent(request.content());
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

    /** Lower-cases the text, escapes LIKE wildcards with '\', and wraps it in %; null/blank means no filter. */
    private static String buildLikePattern(String q) {
        if (q == null || q.isEmpty()) {
            return null;
        }
        String escaped = q.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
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
