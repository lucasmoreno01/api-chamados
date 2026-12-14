package com.example.chamados.dto;

import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;
import com.example.chamados.model.Ticket;

public record TicketResponse(Long id, String titulo, String solicitante, String setor,
                             Priority prioridade, Status status) {

    public static TicketResponse de(Ticket chamado) {
        return new TicketResponse(chamado.getId(), chamado.getTitulo(), chamado.getSolicitante(),
                chamado.getSetor(), chamado.getPrioridade(), chamado.getStatus());
    }
}
