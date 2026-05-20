package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.Attachment;
import com.att.tdp.issueflow.repository.AttachmentRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets/{ticketId}/attachments")
public class AttachmentController {

    private static final long MAX_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_TYPES = List.of(
            "image/png", "image/jpeg", "application/pdf", "text/plain"
    );

    private final AttachmentRepository attachmentRepo;

    public AttachmentController(AttachmentRepository attachmentRepo) {
        this.attachmentRepo = attachmentRepo;
    }

    // POST /tickets/:ticketId/attachments
    @PostMapping
    public Map<String, Object> upload(@PathVariable Long ticketId, @RequestParam("file") MultipartFile file) throws IOException {
        // ולידציה — גודל
        if (file.getSize() > MAX_SIZE) {
            throw new RuntimeException("File exceeds maximum size of 10MB");
        }

        // ולידציה — סוג קובץ
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new RuntimeException("File type not allowed: " + file.getContentType());
        }

        Attachment attachment = new Attachment();
        attachment.setTicketId(ticketId);
        attachment.setFilename(file.getOriginalFilename());
        attachment.setContentType(file.getContentType());
        attachment.setData(file.getBytes());
        attachmentRepo.save(attachment);

        return Map.of(
                "id", attachment.getId(),
                "ticketId", ticketId,
                "filename", attachment.getFilename(),
                "contentType", attachment.getContentType()
        );
    }

    // DELETE /tickets/:ticketId/attachments/:attachmentId
    @DeleteMapping("/{attachmentId}")
    public void delete(@PathVariable Long ticketId, @PathVariable Long attachmentId) {
        Attachment attachment = attachmentRepo.findByIdAndTicketId(attachmentId, ticketId)
                .orElseThrow(() -> new RuntimeException("Attachment not found"));
        attachmentRepo.delete(attachment);
    }
}
