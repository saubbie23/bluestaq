package com.example.demo.repository;

import com.example.demo.model.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {

    Optional<Note> findByIdAndUserId(Long id, String userId);

    boolean existsByIdAndUserId(Long id, String userId);

    /** All notes of a user, newest first, unpaged. */
    List<Note> findByUserIdOrderByLastModifiedAtDesc(String userId);

    /**
     * User-scoped search. {@code likeQ} is a pre-built, lower-cased pattern such as {@code %text%}
     * (or null for no text filter) in which {@code \}, {@code %} and {@code _} in the user text are escaped
     * with {@code \}.
     * Ordering is supplied through the {@link Pageable}'s Sort.
     */
    @Query("""
            SELECT n FROM Note n
            WHERE n.userId = :userId
              AND (:likeQ IS NULL
                   OR LOWER(n.title) LIKE :likeQ ESCAPE '\\'
                   OR LOWER(COALESCE(n.content, '')) LIKE :likeQ ESCAPE '\\')
            """)
    Page<Note> search(@Param("userId") String userId,
                       @Param("likeQ") String likeQ,
                       Pageable pageable);
}
