package com.fabhr.resumebuilder.repository;

import com.fabhr.resumebuilder.entity.Resume;
import com.fabhr.resumebuilder.entity.ResumeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Optional<Resume> findByPublicSlug(String publicSlug);

    @Query("SELECT r FROM Resume r LEFT JOIN FETCH r.template ORDER BY r.updatedAt DESC")
    List<Resume> findAllWithTemplate();

    List<Resume> findByStatusOrderByUpdatedAtDesc(ResumeStatus status);

    @Query("""
            SELECT r FROM Resume r LEFT JOIN FETCH r.template
            WHERE LOWER(r.title) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY r.updatedAt DESC
            """)
    List<Resume> searchByTitle(@Param("q") String query);
}
