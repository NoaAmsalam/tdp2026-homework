package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketStatus;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.model.UserRole;
import com.att.tdp.issueflow.repository.TicketRepository;
import com.att.tdp.issueflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AutoAssignService {

    private final UserRepository userRepo;
    private final TicketRepository ticketRepo;
    private final AuditLogService auditLogService;

    public AutoAssignService(UserRepository userRepo, TicketRepository ticketRepo, AuditLogService auditLogService) {
        this.userRepo = userRepo;
        this.ticketRepo = ticketRepo;
        this.auditLogService = auditLogService;
    }

    // מוצא את ה-DEVELOPER עם הכי פחות טיקטים פתוחים בפרויקט
    public Long findLeastLoadedDeveloper(Long projectId) {
        List<User> developers = userRepo.findAll().stream()
                .filter(u -> u.getRole() == UserRole.DEVELOPER)
                .collect(Collectors.toList());

        if (developers.isEmpty()) return null;

        List<Ticket> projectTickets = ticketRepo.findByProjectIdAndIsDeletedFalse(projectId);

        // סופר כמה טיקטים פתוחים (לא DONE) לכל developer
        Map<Long, Long> workload = new HashMap<>();
        for (User dev : developers) {
            long count = projectTickets.stream()
                    .filter(t -> dev.getId().equals(t.getAssigneeId()))
                    .filter(t -> t.getStatus() != TicketStatus.DONE)
                    .count();
            workload.put(dev.getId(), count);
        }

        // מוצא את מי שיש לו הכי פחות (ties — לפי סדר רישום, oldest first)
        return developers.stream()
                .sorted(Comparator.comparingLong((User u) -> workload.getOrDefault(u.getId(), 0L))
                        .thenComparingLong(User::getId))
                .findFirst()
                .map(User::getId)
                .orElse(null);
    }

    // מחזיר workload לכל ה-developers בפרויקט
    public List<Map<String, Object>> getWorkload(Long projectId) {
        List<User> developers = userRepo.findAll().stream()
                .filter(u -> u.getRole() == UserRole.DEVELOPER)
                .collect(Collectors.toList());

        List<Ticket> projectTickets = ticketRepo.findByProjectIdAndIsDeletedFalse(projectId);

        List<Map<String, Object>> result = new ArrayList<>();
        for (User dev : developers) {
            long count = projectTickets.stream()
                    .filter(t -> dev.getId().equals(t.getAssigneeId()))
                    .filter(t -> t.getStatus() != TicketStatus.DONE)
                    .count();
            Map<String, Object> entry = new HashMap<>();
            entry.put("userId", dev.getId());
            entry.put("username", dev.getUsername());
            entry.put("openTicketCount", count);
            result.add(entry);
        }

        result.sort(Comparator.comparingLong(m -> (Long) m.get("openTicketCount")));
        return result;
    }
}
