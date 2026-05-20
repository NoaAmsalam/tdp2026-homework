package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Mention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MentionRepository extends JpaRepository<Mention, Long> {
    List<Mention> findByCommentId(Long commentId);
    List<Mention> findByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByCommentId(Long commentId);
}
