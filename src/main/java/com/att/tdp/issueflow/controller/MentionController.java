package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.Comment;
import com.att.tdp.issueflow.model.Mention;
import com.att.tdp.issueflow.repository.CommentRepository;
import com.att.tdp.issueflow.service.MentionService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/users/{userId}/mentions")
public class MentionController {

    private final MentionService mentionService;
    private final CommentRepository commentRepo;

    public MentionController(MentionService mentionService, CommentRepository commentRepo) {
        this.mentionService = mentionService;
        this.commentRepo = commentRepo;
    }

    // GET /users/:userId/mentions?page=1&pageSize=10
    @GetMapping
    public Map<String, Object> getMentions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        List<Mention> mentions = mentionService.getMentionsForUser(userId);
        int total = mentions.size();

        // Pagination
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<Mention> pageItems = start < total ? mentions.subList(start, end) : List.of();

        List<Map<String, Object>> data = new ArrayList<>();
        for (Mention m : pageItems) {
            Comment comment = commentRepo.findById(m.getCommentId()).orElse(null);
            if (comment == null) continue;

            Map<String, Object> item = new HashMap<>();
            item.put("id", comment.getId());
            item.put("ticketId", comment.getTicketId());
            item.put("authorId", comment.getAuthorId());
            item.put("content", comment.getContent());
            item.put("mentionedUsers", mentionService.getMentionedUsers(comment.getId()));
            data.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("total", total);
        result.put("page", page);
        return result;
    }
}
