package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByProjectIdAndIsDeletedFalse(Long projectId);
    List<Ticket> findByProjectIdAndIsDeletedTrue(Long projectId);
    Optional<Ticket> findByIdAndIsDeletedFalse(Long id);
}
