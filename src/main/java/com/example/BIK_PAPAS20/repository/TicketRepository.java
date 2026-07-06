package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
