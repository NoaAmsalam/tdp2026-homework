package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CreateTicketRequest;
import com.att.tdp.issueflow.dto.UpdateTicketRequest;
import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketStatus;
import com.att.tdp.issueflow.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepo;
    private final AuditLogService auditLogService;
    private final AutoAssignService autoAssignService;

    private static final List<TicketStatus> STATUS_ORDER = Arrays.asList(
            TicketStatus.TODO, TicketStatus.IN_PROGRESS, TicketStatus.IN_REVIEW, TicketStatus.DONE
    );

    public TicketService(TicketRepository ticketRepo, AuditLogService auditLogService, AutoAssignService autoAssignService) {
        this.ticketRepo = ticketRepo;
        this.auditLogService = auditLogService;
        this.autoAssignService = autoAssignService;
    }

    public List<Ticket> findByProject(Long projectId) {
        return ticketRepo.findByProjectIdAndIsDeletedFalse(projectId);
    }

    public Ticket findById(Long id) {
        return ticketRepo.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Ticket with id " + id + " not found"));
    }

    public Ticket create(CreateTicketRequest req) {
        Ticket ticket = new Ticket();
        ticket.setTitle(req.getTitle());
        ticket.setDescription(req.getDescription());
        ticket.setStatus(req.getStatus() != null ? req.getStatus() : TicketStatus.TODO);
        ticket.setPriority(req.getPriority());
        ticket.setType(req.getType());
        ticket.setProjectId(req.getProjectId());

        // Auto-assignment: if no assignee provided, find least-loaded developer
        if (req.getAssigneeId() != null) {
            ticket.setAssigneeId(req.getAssigneeId());
        } else {
            Long autoAssignee = autoAssignService.findLeastLoadedDeveloper(req.getProjectId());
            if (autoAssignee != null) {
                ticket.setAssigneeId(autoAssignee);
                Ticket saved = ticketRepo.save(ticket);
                auditLogService.log("CREATE", "TICKET", saved.getId(), null, "USER");
                auditLogService.log("AUTO_ASSIGN", "TICKET", saved.getId(), null, "SYSTEM");
                return saved;
            }
        }

        if (req.getDueDate() != null) {
            ticket.setDueDate(LocalDateTime.parse(req.getDueDate().replace("Z", "")));
        }

        Ticket saved = ticketRepo.save(ticket);
        auditLogService.log("CREATE", "TICKET", saved.getId(), req.getAssigneeId(), "USER");
        return saved;
    }

    public Ticket update(Long id, UpdateTicketRequest req) {
        Ticket ticket = findById(id);

        if (ticket.getStatus() == TicketStatus.DONE) {
            throw new RuntimeException("Cannot update a ticket that is DONE");
        }

        if (req.getStatus() != null) {
            int currentIndex = STATUS_ORDER.indexOf(ticket.getStatus());
            int newIndex = STATUS_ORDER.indexOf(req.getStatus());
            if (newIndex <= currentIndex) {
                throw new RuntimeException("Cannot move status backward: " + ticket.getStatus() + " → " + req.getStatus());
            }
            ticket.setStatus(req.getStatus());
        }

        if (req.getTitle() != null) ticket.setTitle(req.getTitle());
        if (req.getDescription() != null) ticket.setDescription(req.getDescription());
        if (req.getPriority() != null) {
            ticket.setPriority(req.getPriority());
            // Manual priority change resets escalation state
            ticket.setIsOverdue(false);
        }
        if (req.getAssigneeId() != null) ticket.setAssigneeId(req.getAssigneeId());
        if (req.getDueDate() != null) {
            ticket.setDueDate(LocalDateTime.parse(req.getDueDate().replace("Z", "")));
        }

        Ticket saved = ticketRepo.save(ticket);
        auditLogService.log("UPDATE", "TICKET", saved.getId(), null, "USER");
        return saved;
    }

    public void delete(Long id) {
        Ticket ticket = findById(id);
        ticket.setIsDeleted(true);
        ticketRepo.save(ticket);
        auditLogService.log("DELETE", "TICKET", id, null, "USER");
    }

    public List<Ticket> findDeleted(Long projectId) {
        return ticketRepo.findByProjectIdAndIsDeletedTrue(projectId);
    }

    public void restore(Long id) {
        Ticket ticket = ticketRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket with id " + id + " not found"));
        ticket.setIsDeleted(false);
        ticketRepo.save(ticket);
        auditLogService.log("RESTORE", "TICKET", id, null, "USER");
    }
}
