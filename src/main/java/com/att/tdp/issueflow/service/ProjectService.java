package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CreateProjectRequest;
import com.att.tdp.issueflow.dto.UpdateProjectRequest;
import com.att.tdp.issueflow.model.Project;
import com.att.tdp.issueflow.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepo;
    private final AuditLogService auditLogService;

    public ProjectService(ProjectRepository projectRepo, AuditLogService auditLogService) {
        this.projectRepo = projectRepo;
        this.auditLogService = auditLogService;
    }

    public List<Project> findAll() {
        return projectRepo.findByIsDeletedFalse();
    }

    public Project findById(Long id) {
        return projectRepo.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Project with id " + id + " not found"));
    }

    public Project create(CreateProjectRequest req) {
        Project project = new Project();
        project.setName(req.getName());
        project.setDescription(req.getDescription());
        project.setOwnerId(req.getOwnerId());
        Project saved = projectRepo.save(project);
        auditLogService.log("CREATE", "PROJECT", saved.getId(), req.getOwnerId(), "USER");
        return saved;
    }

    public Project update(Long id, UpdateProjectRequest req) {
        Project project = findById(id);
        if (req.getName() != null) project.setName(req.getName());
        if (req.getDescription() != null) project.setDescription(req.getDescription());
        Project saved = projectRepo.save(project);
        auditLogService.log("UPDATE", "PROJECT", saved.getId(), null, "USER");
        return saved;
    }

    public void delete(Long id) {
        Project project = findById(id);
        project.setIsDeleted(true);
        projectRepo.save(project);
        auditLogService.log("DELETE", "PROJECT", id, null, "USER");
    }

    public List<Project> findDeleted() {
        return projectRepo.findByIsDeletedTrue();
    }

    public void restore(Long id) {
        Project project = projectRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Project with id " + id + " not found"));
        project.setIsDeleted(false);
        projectRepo.save(project);
        auditLogService.log("RESTORE", "PROJECT", id, null, "USER");
    }
}
