package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.CreateProjectRequest;
import com.att.tdp.issueflow.dto.UpdateProjectRequest;
import com.att.tdp.issueflow.model.Project;
import com.att.tdp.issueflow.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> findAll() {
        return projectService.findAll();
    }

    @GetMapping("/deleted")
    public List<Project> findDeleted() {
        return projectService.findDeleted();
    }

    @GetMapping("/{id}")
    public Project findById(@PathVariable Long id) {
        return projectService.findById(id);
    }

    @PostMapping
    public Project create(@Valid @RequestBody CreateProjectRequest req) {
        return projectService.create(req);
    }

    @PatchMapping("/{id}")
    public Project update(@PathVariable Long id, @RequestBody UpdateProjectRequest req) {
        return projectService.update(id, req);
    }

    // Soft delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }

    @PostMapping("/{id}/restore")
    public void restore(@PathVariable Long id) {
        projectService.restore(id);
    }
}
