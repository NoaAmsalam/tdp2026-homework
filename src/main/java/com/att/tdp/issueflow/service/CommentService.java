package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CreateCommentRequest;
import com.att.tdp.issueflow.dto.UpdateCommentRequest;
import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepo;
    private final AuditLogService auditLogService;
    private final MentionService mentionService;

    public CommentService(CommentRepository commentRepo, AuditLogService auditLogService, MentionService mentionService) {
        this.commentRepo = commentRepo;
        this.auditLogService = auditLogService;
        this.mentionService = mentionService;
    }

    public List<Comment> findByTicket(Long ticketId) {
        return commentRepo.findByTicketId(ticketId);
    }

    public Comment create(Long ticketId, CreateCommentRequest req) {
        Comment comment = new Comment();
        comment.setTicketId(ticketId);
        comment.setAuthorId(req.getAuthorId());
        comment.setContent(req.getContent());
        Comment saved = commentRepo.save(comment);
        auditLogService.log("CREATE", "COMMENT", saved.getId(), req.getAuthorId(), "USER");
        // Process @mentions
        mentionService.processMentions(saved.getId(), req.getContent());
        return saved;
    }

    public Comment update(Long ticketId, Long commentId, UpdateCommentRequest req) {
        Comment comment = commentRepo.findByIdAndTicketId(commentId, ticketId)
                .orElseThrow(() -> new RuntimeException("Comment " + commentId + " not found"));
        comment.setContent(req.getContent());
        comment.setUpdatedAt(LocalDateTime.now());
        Comment saved = commentRepo.save(comment);
        auditLogService.log("UPDATE", "COMMENT", saved.getId(), null, "USER");
        // Re-evaluate mentions
        mentionService.processMentions(saved.getId(), req.getContent());
        return saved;
    }

    public void delete(Long ticketId, Long commentId) {
        Comment comment = commentRepo.findByIdAndTicketId(commentId, ticketId)
                .orElseThrow(() -> new RuntimeException("Comment " + commentId + " not found"));
        commentRepo.delete(comment);
        auditLogService.log("DELETE", "COMMENT", commentId, null, "USER");
    }
}
