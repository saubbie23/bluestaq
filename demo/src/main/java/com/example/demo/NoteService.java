package com.example.demo;

import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import com.example.demo.exception.NoteNotFoundException;
import com.example.demo.model.Notes;
import com.example.demo.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Business logic for user-scoped notes. Every lookup includes the user id, so a note
 * owned by another user is indistinguishable from a missing one.
 */
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    @Transactional
    public NoteResponse create(String userId, NoteRequest request) {
        Instant now = Instant.now();
        Notes note = Notes.builder()
                .userId(userId)
                .title(request.title())
                .content(request.content())
                .tags(copyTags(request.tags()))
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
    public Page<NoteResponse> list(String userId, String q, String tag, Pageable pageable) {
        String likeQ = buildLikePattern(q);
        String tagFilter = (tag == null || tag.isEmpty()) ? null : tag;
        // Always order newest first; ignore any sort on the incoming pageable.
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Order.desc("lastModifiedAt"), Sort.Order.desc("id")));
        return noteRepository.search(userId, likeQ, tagFilter, sorted).map(this::toResponse);
    }

    @Transactional
    public NoteResponse update(String userId, Long id, NoteRequest request) {
        Notes note = find(userId, id);
        note.setTitle(request.title());
        note.setContent(request.content());
        note.getTags().clear();
        note.getTags().addAll(copyTags(request.tags()));
        note.setLastModifiedAt(Instant.now());
        return toResponse(noteRepository.saveAndFlush(note));
    }

    @Transactional
    public void delete(String userId, Long id) {
        noteRepository.delete(find(userId, id));
    }

    private Notes find(String userId, Long id) {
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

    private static List<String> copyTags(List<String> tags) {
        return tags == null ? new ArrayList<>() : new ArrayList<>(tags);
    }

    private NoteResponse toResponse(Notes note) {
        return NoteResponse.builder()
                .id(note.getId())
                .userId(note.getUserId())
                .title(note.getTitle())
                .content(note.getContent())
                .tags(new ArrayList<>(note.getTags()))
                .createdAt(note.getCreatedAt())
                .lastModifiedAt(note.getLastModifiedAt())
                .build();
    }
}
