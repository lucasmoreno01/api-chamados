package com.example.chamados.dto;

import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;

public record TicketRequest(String titulo, String solicitante, String setor, Priority prioridade, Status status) {
}
