package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketPriority;
import com.att.tdp.issueflow.model.TicketStatus;
import com.att.tdp.issueflow.repository.TicketRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EscalationService {

    private final TicketRepository ticketRepo;
    private final AuditLogService auditLogService;

    public EscalationService(TicketRepository ticketRepo, AuditLogService auditLogService) {
        this.ticketRepo = ticketRepo;
        this.auditLogService = auditLogService;
    }

    // runs every 60 seconds to check for overdue tickets
    @Scheduled(fixedRate = 60000)
    public void escalateOverdueTickets() {
        List<Ticket> allTickets = ticketRepo.findAll();

        for (Ticket ticket : allTickets) {
            // רק טיקטים עם dueDate, שלא נמחקו, ושלא DONE
            if (ticket.getDueDate() == null) continue;
            if (ticket.getIsDeleted()) continue;
            if (ticket.getStatus() == TicketStatus.DONE) continue;
            if (ticket.getDueDate().isAfter(LocalDateTime.now())) continue; // עוד לא overdue

            // אם כבר CRITICAL — רק מסמן isOverdue
            if (ticket.getPriority() == TicketPriority.CRITICAL) {
                if (!ticket.getIsOverdue()) {
                    ticket.setIsOverdue(true);
                    ticketRepo.save(ticket);
                }
                continue;
            }

            // מעלה priority רמה אחת
            TicketPriority newPriority = promoteOnce(ticket.getPriority());
            ticket.setPriority(newPriority);

            if (newPriority == TicketPriority.CRITICAL) {
                ticket.setIsOverdue(true);
            }

            ticketRepo.save(ticket);
            auditLogService.log("ESCALATE", "TICKET", ticket.getId(), null, "SYSTEM");
        }
    }

    private TicketPriority promoteOnce(TicketPriority current) {
        return switch (current) {
            case LOW -> TicketPriority.MEDIUM;
            case MEDIUM -> TicketPriority.HIGH;
            case HIGH -> TicketPriority.CRITICAL;
            case CRITICAL -> TicketPriority.CRITICAL;
        };
    }
}
