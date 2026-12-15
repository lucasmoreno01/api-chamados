package com.example.chamados.controllers;

import com.example.chamados.dto.TicketRequest;
import com.example.chamados.dto.TicketResponse;
import com.example.chamados.model.Priority;
import com.example.chamados.model.Status;
import com.example.chamados.model.Ticket;
import com.example.chamados.repository.TicketRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/chamados")
public class TicketsController {

    private final TicketRepository ticketRepository;

    public TicketsController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public List<TicketResponse> listarTodos() {
        return converter(ticketRepository.findAll(Sort.by("id")));
    }

    @GetMapping("/{id}")
    public TicketResponse buscarPorId(@PathVariable Long id) {
        return TicketResponse.de(encontrarChamado(id));
    }

    @GetMapping("/setor")
    public List<TicketResponse> filtrarPorSetor(@RequestParam String nome) {
        return converter(ticketRepository.findBySetorIgnoreCase(nome.trim()));
    }

    @GetMapping("/prioridade")
    public List<TicketResponse> filtrarPorPrioridade(@RequestParam String nivel) {
        Priority prioridade;
        try {
            prioridade = Priority.valueOf(nivel.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Prioridade inválida. Use BAIXA, MEDIA ou ALTA.");
        }
        return converter(ticketRepository.findByPrioridade(prioridade));
    }

    @GetMapping("/busca")
    public List<TicketResponse> buscarPorTitulo(@RequestParam String texto) {
        return converter(ticketRepository.findByTituloContainingIgnoreCase(texto.trim()));
    }

    @GetMapping("/criticos")
    public List<TicketResponse> listarCriticos() {
        return converter(ticketRepository.findByPrioridadeAndStatusNot(Priority.ALTA, Status.RESOLVIDO));
    }

    @GetMapping("/resumo")
    public Map<String, Long> resumoPorStatus() {
        Map<String, Long> resumo = new LinkedHashMap<>();
        for (Status status : Status.values()) {
            resumo.put(status.name().toLowerCase(Locale.ROOT), 0L);
        }

        long total = 0;
        for (TicketRepository.ContagemPorStatus contagem : ticketRepository.contarPorStatus()) {
            resumo.put(contagem.getStatus().name().toLowerCase(Locale.ROOT), contagem.getQuantidade());
            total += contagem.getQuantidade();
        }
        resumo.put("total", total);
        return resumo;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> cadastrar(@RequestBody TicketRequest dados) {
        validarCampos(dados);
        Ticket novo = new Ticket(null, dados.titulo(), dados.solicitante(), dados.setor(),
                dados.prioridade(), Status.ABERTO);
        TicketResponse resposta = TicketResponse.de(ticketRepository.save(novo));
        return ResponseEntity.created(URI.create("/chamados/" + resposta.id())).body(resposta);
    }

    @PutMapping("/{id}")
    @Transactional
    public TicketResponse atualizar(@PathVariable Long id, @RequestBody TicketRequest dados) {
        Ticket chamado = encontrarChamado(id);
        validarCampos(dados);
        if (dados.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o status.");
        }

        chamado.setTitulo(dados.titulo());
        chamado.setSolicitante(dados.solicitante());
        chamado.setSetor(dados.setor());
        chamado.setPrioridade(dados.prioridade());
        chamado.setStatus(dados.status());
        return TicketResponse.de(ticketRepository.save(chamado));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (ticketRepository.excluirPorId(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.noContent().build();
    }

    private Ticket encontrarChamado(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private static List<TicketResponse> converter(List<Ticket> chamados) {
        return chamados.stream().map(TicketResponse::de).toList();
    }

    private static void validarCampos(TicketRequest dados) {
        if (dados == null || vazio(dados.titulo()) || vazio(dados.solicitante()) || vazio(dados.setor())
                || dados.prioridade() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe titulo, solicitante, setor e prioridade.");
        }
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
