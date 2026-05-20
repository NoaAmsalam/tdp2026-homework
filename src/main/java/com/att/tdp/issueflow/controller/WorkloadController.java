package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.service.AutoAssignService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects/{projectId}/workload")
public class WorkloadController {

    private final AutoAssignService autoAssignService;

    public WorkloadController(AutoAssignService autoAssignService) {
        this.autoAssignService = autoAssignService;
    }

    // GET /projects/:projectId/workload
    @GetMapping
    public List<Map<String, Object>> getWorkload(@PathVariable Long projectId) {
        return autoAssignService.getWorkload(projectId);
    }
}
