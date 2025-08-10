package com.owen.bethecoach.models;

import lombok.Data;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "stadium_tickets")
public class StadiumTicket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "ticket_number", unique = true, nullable = false)
    private String ticketNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "ticket_type", nullable = false)
    private TicketType ticketType;

    @Column(name = "seat_section")
    private String seatSection;

    @Column(name = "seat_number")
    private String seatNumber;

    @Column(name = "is_used")
    private Boolean isUsed = false;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum TicketType {
        REGULAR, VIP, PLATINUM_PACKAGE
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void markAsUsed() {
        isUsed = true;
        usedAt = LocalDateTime.now();
    }

    public boolean isValid() {
        return !isUsed && (expiresAt == null || LocalDateTime.now().isBefore(expiresAt));
    }

    public String getDisplayTicketNumber() {
        return "TKT-" + ticketNumber.substring(0, 8).toUpperCase();
    }
} 