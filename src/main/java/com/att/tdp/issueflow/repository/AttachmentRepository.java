package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    Optional<Attachment> findByIdAndTicketId(Long id, Long ticketId);
}
