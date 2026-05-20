package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.dto.CreateTicketRequest;
import com.att.tdp.issueflow.dto.UpdateTicketRequest;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // GET /tickets?projectId=1
    @GetMapping
    public List<Ticket> findByProject(@RequestParam Long projectId) {
        return ticketService.findByProject(projectId);
    }

    // GET /tickets/deleted?projectId=1
    @GetMapping("/deleted")
    public List<Ticket> findDeleted(@RequestParam Long projectId) {
        return ticketService.findDeleted(projectId);
    }

    // GET /tickets/:id
    @GetMapping("/{id}")
    public Ticket findById(@PathVariable Long id) {
        return ticketService.findById(id);
    }

    // POST /tickets
    @PostMapping
    public Ticket create(@Valid @RequestBody CreateTicketRequest req) {
        return ticketService.create(req);
    }

    // PATCH /tickets/:id
    @PatchMapping("/{id}")
    public Ticket update(@PathVariable Long id, @RequestBody UpdateTicketRequest req) {
        return ticketService.update(id, req);
    }

    // DELETE /tickets/:id — soft delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ticketService.delete(id);
    }

    // POST /tickets/:id/restore
    @PostMapping("/{id}/restore")
    public void restore(@PathVariable Long id) {
        ticketService.restore(id);
    }
}
