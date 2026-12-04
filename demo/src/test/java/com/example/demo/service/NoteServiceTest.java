package com.example.demo.service;

import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import com.example.demo.exception.NoteNotFoundException;
import com.example.demo.model.Note;
import com.example.demo.repository.NoteRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class NoteServiceTest {

    private NoteRepository repository;
    private NoteService service;

    @Before
    public void setUp() {
        repository = Mockito.mock(NoteRepository.class);
        service = new NoteService(repository);
    }

    private Note note(Long id, String userId, String title, String content, Instant ts) {
        return Note.builder().id(id).userId(userId).title(title).content(content)
                .createdAt(ts).lastModifiedAt(ts).build();
    }

    @Test
    public void createSetsFieldsAndEqualTimestamps() {
        when(repository.save(any(Note.class))).thenAnswer(inv -> {
            Note n = inv.getArgument(0);
            n.setId(7L);
            return n;
        });

        NoteResponse r = service.create("u1", new NoteRequest("T", "C"));

        assertEquals(Long.valueOf(7L), r.getId());
        assertEquals("u1", r.getUserId());
        assertEquals("T", r.getTitle());
        assertEquals("C", r.getContent());
        assertNotNull(r.getCreatedAt());
        assertEquals(r.getCreatedAt(), r.getLastModifiedAt());
    }

    @Test
    public void getReturnsExistingNote() {
        Instant ts = Instant.parse("2024-01-01T00:00:00Z");
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(note(1L, "u1", "T", "C", ts)));

        NoteResponse r = service.get("u1", 1L);

        assertEquals(Long.valueOf(1L), r.getId());
        assertEquals("T", r.getTitle());
        assertEquals(ts, r.getCreatedAt());
    }

    @Test(expected = NoteNotFoundException.class)
    public void getThrowsWhenMissing() {
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.empty());
        service.get("u1", 1L);
    }

    @Test
    public void updateChangesFieldsAndLastModified() {
        Instant old = Instant.parse("2020-01-01T00:00:00Z");
        Note existing = note(1L, "u1", "Old", "OldC", old);
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(existing));
        when(repository.saveAndFlush(any(Note.class))).thenAnswer(inv -> inv.getArgument(0));

        NoteResponse r = service.update("u1", 1L, new NoteRequest("New", "NewC"));

        assertEquals("New", r.getTitle());
        assertEquals("NewC", r.getContent());
        assertEquals(old, r.getCreatedAt());
        assertTrue(r.getLastModifiedAt().isAfter(old));
    }

    @Test(expected = NoteNotFoundException.class)
    public void updateThrowsWhenMissing() {
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.empty());
        service.update("u1", 1L, new NoteRequest("New", "NewC"));
    }

    @Test
    public void deleteRemovesExistingNote() {
        Note existing = note(1L, "u1", "T", "C", Instant.now());
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.of(existing));

        service.delete("u1", 1L);

        verify(repository).delete(existing);
    }

    @Test
    public void deleteThrowsWhenMissing() {
        when(repository.findByIdAndUserId(1L, "u1")).thenReturn(Optional.empty());
        try {
            service.delete("u1", 1L);
            throw new AssertionError("expected NoteNotFoundException");
        } catch (NoteNotFoundException expected) {
            verify(repository, never()).delete(any(Note.class));
        }
    }

    @Test
    public void listAllMapsInRepositoryOrder() {
        Instant ts = Instant.now();
        when(repository.findByUserIdOrderByLastModifiedAtDesc("u1")).thenReturn(List.of(
                note(2L, "u1", "B", "b", ts), note(1L, "u1", "A", "a", ts)));

        List<NoteResponse> result = service.listAll("u1");

        assertEquals(2, result.size());
        assertEquals(Long.valueOf(2L), result.get(0).getId());
        assertEquals("B", result.get(0).getTitle());
        assertEquals(Long.valueOf(1L), result.get(1).getId());
    }

    @Test
    public void listAllReturnsEmptyList() {
        when(repository.findByUserIdOrderByLastModifiedAtDesc("u1")).thenReturn(List.of());
        assertTrue(service.listAll("u1").isEmpty());
        assertFalse(service.listAll("u1") == null);
    }
}
