package com.example.chamados.repository;

import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;
import com.example.chamados.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findBySetorIgnoreCase(String setor);

    List<Ticket> findByPrioridade(Priority prioridade);

    List<Ticket> findByTituloContainingIgnoreCase(String texto);

    List<Ticket> findByPrioridadeAndStatusNot(Priority prioridade, Status status);

    @Query("select t.status as status, count(t) as quantidade from Ticket t group by t.status")
    List<ContagemPorStatus> contarPorStatus();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from Ticket t where t.id = :id")
    int excluirPorId(@Param("id") Long id);

    interface ContagemPorStatus {
        Status getStatus();

        long getQuantidade();
    }
}
