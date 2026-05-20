package com.att.tdp.issueflow.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_dependencies")
public class TicketDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ticketId; // הטיקט שנחסם

    @Column(nullable = false)
    private Long blockedById; // הטיקט שחוסם

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }

    public Long getBlockedById() { return blockedById; }
    public void setBlockedById(Long blockedById) { this.blockedById = blockedById; }
}
