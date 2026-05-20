package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByEntityType(String entityType);
    List<AuditLog> findByEntityId(Long entityId);
    List<AuditLog> findByAction(String action);
    List<AuditLog> findByActor(String actor);
}
