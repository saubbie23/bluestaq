package com.example.demo.repository;

import com.example.demo.model.Notes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NoteRepository extends JpaRepository<Notes, Long> {

    Optional<Notes> findByIdAndTeamId(Long id, String teamId);

    boolean existsByIdAndTeamId(Long id, String teamId);

    /**
     * Team-scoped search. {@code likeQ} is a pre-built, lower-cased pattern such as {@code %text%}
     * (or null for no text filter) in which {@code \}, {@code %} and {@code _} in the user text are escaped
     * with {@code \}; {@code tag} is an exact tag (or null for no tag filter).
     * Ordering is supplied through the {@link Pageable}'s Sort.
     */
    @Query("""
            SELECT n FROM Notes n
            WHERE n.teamId = :teamId
              AND (:likeQ IS NULL
                   OR LOWER(n.title) LIKE :likeQ ESCAPE '\\'
                   OR LOWER(COALESCE(n.content, '')) LIKE :likeQ ESCAPE '\\')
              AND (:tag IS NULL OR :tag MEMBER OF n.tags)
            """)
    Page<Notes> search(@Param("teamId") String teamId,
                       @Param("likeQ") String likeQ,
                       @Param("tag") String tag,
                       Pageable pageable);
}