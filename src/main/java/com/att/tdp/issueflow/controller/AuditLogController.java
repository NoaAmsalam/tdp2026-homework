package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.AuditLog;
import com.att.tdp.issueflow.service.AuditLogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    // GET /audit-logs?entityType=TICKET&entityId=5&action=CREATE&actor=USER
    @GetMapping
    public List<AuditLog> findAll(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String actor) {
        return auditLogService.findAll(entityType, entityId, action, actor);
    }
}
