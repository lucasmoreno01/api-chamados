package com.example.chamados;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketsControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveListarOsDezChamadosDeDemonstracao() throws Exception {
        mockMvc.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
    }

    @Test
    void deveBuscarChamadoPorId() throws Exception {
        mockMvc.perform(get("/chamados/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Computador não liga"));
    }

    @Test
    void deveRetornar404ParaConsultaDeIdInexistente() throws Exception {
        mockMvc.perform(get("/chamados/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveFiltrarSetorSemDiferenciarMaiusculas() throws Exception {
        mockMvc.perform(get("/chamados/setor").param("nome", "financeiro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[*].setor", everyItem(equalTo("Financeiro"))));
    }

    @Test
    void deveFiltrarPrioridadeBuscarTituloEListarCriticos() throws Exception {
        mockMvc.perform(get("/chamados/prioridade").param("nivel", "alta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));

        mockMvc.perform(get("/chamados/busca").param("texto", "IMPRESSORA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/chamados/criticos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void deveRetornarResumoPorStatus() throws Exception {
        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aberto").value(4))
                .andExpect(jsonPath("$.em_andamento").value(3))
                .andExpect(jsonPath("$.resolvido").value(3))
                .andExpect(jsonPath("$.total").value(10));
    }

    @Test
    void deveCadastrarComStatusAbertoE201() throws Exception {
        mockMvc.perform(post("/chamados")
                        .contentType("application/json")
                        .content("""
                                {"titulo":"Falha no projetor","solicitante":"Iago",\
                                 "setor":"TI","prioridade":"ALTA"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    void deveAtualizarORegistroExistenteEManterSeuId() throws Exception {
        mockMvc.perform(put("/chamados/1")
                        .contentType("application/json")
                        .content("""
                                {"titulo":"Computador reparado","solicitante":"Lucas",\
                                 "setor":"Financeiro","prioridade":"MEDIA",\
                                 "status":"EM_ANDAMENTO"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Computador reparado"))
                .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));

        mockMvc.perform(get("/chamados/resumo"))
                .andExpect(jsonPath("$.total").value(10));
    }

    @Test
    void deveRetornar404AoAtualizarIdInexistente() throws Exception {
        mockMvc.perform(put("/chamados/999")
                        .contentType("application/json")
                        .content("""
                                {"titulo":"Chamado","solicitante":"Pessoa",\
                                 "setor":"TI","prioridade":"BAIXA",\
                                 "status":"ABERTO"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirEDevolver404NasProximasConsultas() throws Exception {
        mockMvc.perform(delete("/chamados/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/chamados/1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/chamados/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar400ParaDadosInvalidos() throws Exception {
        mockMvc.perform(post("/chamados")
                        .contentType("application/json")
                        .content("null"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/chamados/prioridade").param("nivel", "urgente"))
                .andExpect(status().isBadRequest());
    }
}
