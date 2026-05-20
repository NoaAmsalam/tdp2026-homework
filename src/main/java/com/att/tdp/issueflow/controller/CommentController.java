package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.CreateCommentRequest;
import com.att.tdp.issueflow.dto.UpdateCommentRequest;
import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets/{ticketId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // GET /tickets/:ticketId/comments
    @GetMapping
    public List<Comment> findAll(@PathVariable Long ticketId) {
        return commentService.findByTicket(ticketId);
    }

    // POST /tickets/:ticketId/comments
    @PostMapping
    public Comment create(@PathVariable Long ticketId, @Valid @RequestBody CreateCommentRequest req) {
        return commentService.create(ticketId, req);
    }

    // PATCH /tickets/:ticketId/comments/:commentId
    @PatchMapping("/{commentId}")
    public Comment update(@PathVariable Long ticketId, @PathVariable Long commentId, @Valid @RequestBody UpdateCommentRequest req) {
        return commentService.update(ticketId, commentId, req);
    }

    // DELETE /tickets/:ticketId/comments/:commentId
    @DeleteMapping("/{commentId}")
    public void delete(@PathVariable Long ticketId, @PathVariable Long commentId) {
        commentService.delete(ticketId, commentId);
    }
}
