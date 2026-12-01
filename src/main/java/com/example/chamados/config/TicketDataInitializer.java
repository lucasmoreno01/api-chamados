package com.example.chamados.config;

import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;
import com.example.chamados.model.Ticket;
import com.example.chamados.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class TicketDataInitializer {

    @Bean
    CommandLineRunner initializeTickets(TicketRepository ticketRepository) {
        return args -> {
            if (ticketRepository.count() != 0) {
                return;
            }

            ticketRepository.saveAll(List.of(
                    new Ticket(null, "Computador não liga", "Lucas", "Financeiro", Priority.ALTA, Status.ABERTO),
                    new Ticket(null, "Impressora sem conexão", "Mariana", "RH", Priority.MEDIA, Status.EM_ANDAMENTO),
                    new Ticket(null, "Solicitação de acesso ao sistema", "Pedro", "Comercial", Priority.BAIXA, Status.RESOLVIDO),
                    new Ticket(null, "Internet instável", "Ana", "TI", Priority.ALTA, Status.EM_ANDAMENTO),
                    new Ticket(null, "Monitor com defeito", "Carlos", "Financeiro", Priority.MEDIA, Status.ABERTO),
                    new Ticket(null, "Problema no login", "Julia", "RH", Priority.ALTA, Status.RESOLVIDO),
                    new Ticket(null, "Instalação de software", "Rafael", "Comercial", Priority.BAIXA, Status.ABERTO),
                    new Ticket(null, "Teclado não funciona", "Beatriz", "TI", Priority.MEDIA, Status.EM_ANDAMENTO),
                    new Ticket(null, "Erro no sistema financeiro", "Marcos", "Financeiro", Priority.ALTA, Status.ABERTO),
                    new Ticket(null, "Configuração de impressora", "Fernanda", "RH", Priority.BAIXA, Status.RESOLVIDO)
            ));
        };
    }
}
