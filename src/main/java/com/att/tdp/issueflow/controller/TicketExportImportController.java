package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.Ticket;
import com.att.tdp.issueflow.model.TicketPriority;
import com.att.tdp.issueflow.model.TicketStatus;
import com.att.tdp.issueflow.model.TicketType;
import com.att.tdp.issueflow.repository.TicketRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

@RestController
@RequestMapping("/tickets")
public class TicketExportImportController {

    private final TicketRepository ticketRepo;

    public TicketExportImportController(TicketRepository ticketRepo) {
        this.ticketRepo = ticketRepo;
    }

    // GET /tickets/export?projectId=1
    @GetMapping("/export")
    public void exportCsv(@RequestParam Long projectId, HttpServletResponse response) throws IOException {
        List<Ticket> tickets = ticketRepo.findByProjectIdAndIsDeletedFalse(projectId);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=tickets.csv");

        PrintWriter writer = response.getWriter();
        CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                .setHeader("id", "title", "description", "status", "priority", "type", "assigneeId")
                .build());

        for (Ticket t : tickets) {
            printer.printRecord(t.getId(), t.getTitle(), t.getDescription(),
                    t.getStatus(), t.getPriority(), t.getType(), t.getAssigneeId());
        }
        printer.flush();
    }

    // POST /tickets/import
    @PostMapping("/import")
    public Map<String, Object> importCsv(@RequestParam("file") MultipartFile file, @RequestParam Long projectId) throws IOException {
        int created = 0;
        int failed = 0;
        List<String> errors = new ArrayList<>();

        Reader reader = new InputStreamReader(file.getInputStream());
        CSVParser parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).build().parse(reader);

        for (CSVRecord record : parser) {
            try {
                Ticket ticket = new Ticket();
                ticket.setTitle(record.get("title"));
                ticket.setDescription(record.get("description"));
                ticket.setStatus(TicketStatus.valueOf(record.get("status")));
                ticket.setPriority(TicketPriority.valueOf(record.get("priority")));
                ticket.setType(TicketType.valueOf(record.get("type")));
                ticket.setProjectId(projectId);
                String assigneeId = record.get("assigneeId");
                if (assigneeId != null && !assigneeId.isBlank()) {
                    ticket.setAssigneeId(Long.parseLong(assigneeId));
                }
                ticketRepo.save(ticket);
                created++;
            } catch (Exception e) {
                failed++;
                errors.add("Row " + record.getRecordNumber() + ": " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("created", created);
        result.put("failed", failed);
        result.put("errors", errors);
        return result;
    }
}
