package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.service.DependencyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets/{ticketId}/dependencies")
public class DependencyController {

    private final DependencyService dependencyService;

    public DependencyController(DependencyService dependencyService) {
        this.dependencyService = dependencyService;
    }

    // POST /tickets/:ticketId/dependencies
    @PostMapping
    public void addDependency(@PathVariable Long ticketId, @RequestBody Map<String, Long> body) {
        dependencyService.addDependency(ticketId, body.get("blockedBy"));
    }

    // GET /tickets/:ticketId/dependencies
    @GetMapping
    public List<Map<String, Object>> listDependencies(@PathVariable Long ticketId) {
        return dependencyService.listDependencies(ticketId);
    }

    // DELETE /tickets/:ticketId/dependencies/:blockerId
    @DeleteMapping("/{blockerId}")
    public void removeDependency(@PathVariable Long ticketId, @PathVariable Long blockerId) {
        dependencyService.removeDependency(ticketId, blockerId);
    }
}
