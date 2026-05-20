package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketDependency;
import com.att.tdp.issueflow.repository.TicketDependencyRepository;
import com.att.tdp.issueflow.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DependencyService {

    private final TicketDependencyRepository depRepo;
    private final TicketRepository ticketRepo;

    public DependencyService(TicketDependencyRepository depRepo, TicketRepository ticketRepo) {
        this.depRepo = depRepo;
        this.ticketRepo = ticketRepo;
    }

    // הוספת dependency
    public void addDependency(Long ticketId, Long blockedById) {
        Ticket ticket = ticketRepo.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket " + ticketId + " not found"));
        Ticket blocker = ticketRepo.findById(blockedById)
                .orElseThrow(() -> new RuntimeException("Blocker ticket " + blockedById + " not found"));

        // שני הטיקטים חייבים להיות באותו פרויקט
        if (!ticket.getProjectId().equals(blocker.getProjectId())) {
            throw new RuntimeException("Both tickets must belong to the same project");
        }

        TicketDependency dep = new TicketDependency();
        dep.setTicketId(ticketId);
        dep.setBlockedById(blockedById);
        depRepo.save(dep);
    }

    // רשימת blockers
    public List<Map<String, Object>> listDependencies(Long ticketId) {
        List<TicketDependency> deps = depRepo.findByTicketId(ticketId);
        return deps.stream().map(dep -> {
            Ticket blocker = ticketRepo.findById(dep.getBlockedById()).orElse(null);
            if (blocker == null) return null;
            return Map.<String, Object>of(
                    "id", blocker.getId(),
                    "title", blocker.getTitle(),
                    "status", blocker.getStatus().name()
            );
        }).filter(m -> m != null).collect(Collectors.toList());
    }

    // הסרת dependency
    public void removeDependency(Long ticketId, Long blockerId) {
        TicketDependency dep = depRepo.findByTicketIdAndBlockedById(ticketId, blockerId)
                .orElseThrow(() -> new RuntimeException("Dependency not found"));
        depRepo.delete(dep);
    }

    // בודק אם יש blockers פתוחים (לא DONE)
    public boolean hasUnresolvedBlockers(Long ticketId) {
        List<TicketDependency> deps = depRepo.findByTicketId(ticketId);
        for (TicketDependency dep : deps) {
            Ticket blocker = ticketRepo.findById(dep.getBlockedById()).orElse(null);
            if (blocker != null && blocker.getStatus() != com.att.tdp.issueflow.model.TicketStatus.DONE) {
                return true;
            }
        }
        return false;
    }
}
