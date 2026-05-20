package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.AuditLog;
import com.att.tdp.issueflow.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepo;

    public AuditLogService(AuditLogRepository auditLogRepo) {
        this.auditLogRepo = auditLogRepo;
    }

    // שומר log חדש
    public void log(String action, String entityType, Long entityId, Long performedBy, String actor) {
        AuditLog entry = new AuditLog();
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setPerformedBy(performedBy);
        entry.setActor(actor);
        auditLogRepo.save(entry);
    }

    // שליפה עם פילטרים אופציונליים
    public List<AuditLog> findAll(String entityType, Long entityId, String action, String actor) {
        if (entityType != null) return auditLogRepo.findByEntityType(entityType);
        if (entityId != null) return auditLogRepo.findByEntityId(entityId);
        if (action != null) return auditLogRepo.findByAction(action);
        if (actor != null) return auditLogRepo.findByActor(actor);
        return auditLogRepo.findAll();
    }
}
