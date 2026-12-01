package com.example.chamados.repository;

import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;
import com.example.chamados.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findBySetorIgnoreCase(String setor);

    List<Ticket> findByPrioridade(Priority prioridade);

    List<Ticket> findByTituloContainingIgnoreCase(String texto);

    List<Ticket> findByPrioridadeAndStatusNot(Priority prioridade, Status status);

    long countByStatus(Status status);
}
