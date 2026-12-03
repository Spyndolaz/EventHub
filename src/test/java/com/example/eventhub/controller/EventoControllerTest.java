package com.example.eventhub.controller;

import com.example.eventhub.dto.categoria.CategoriaResumoResponse;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.dto.local.LocalResumoResponse;
import com.example.eventhub.exception.ResourceNotFoundException;
import com.example.eventhub.service.EventoService;
import com.example.eventhub.status.StatusEvento;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = EventoController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class EventoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventoService eventoService;

    @Test
    void deveCriarEventoComStatus201ELocation() throws Exception {
        when(eventoService.cadastrar(any())).thenReturn(eventoResponse());

        mockMvc.perform(post("/api/v1/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Workshop",
                                  "descricao": "Descricao",
                                  "data": "%s",
                                  "horario": "19:00:00",
                                  "limiteParticipantes": 30,
                                  "categoriaId": 1,
                                  "localId": 1
                                }
                                """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    void deveRetornar400QuandoDtoInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/eventos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": " ",
                                  "limiteParticipantes": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nome").exists())
                .andExpect(jsonPath("$.fieldErrors.data").exists())
                .andExpect(jsonPath("$.fieldErrors.limiteParticipantes").exists());
    }

    @Test
    void deveRetornar404QuandoEventoNaoExiste() throws Exception {
        when(eventoService.buscarPorId(99L))
                .thenThrow(new ResourceNotFoundException("Evento nao encontrado"));

        mockMvc.perform(get("/api/v1/eventos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Evento nao encontrado"));
    }

    @Test
    void deveRetornar204AoExcluirEvento() throws Exception {
        doNothing().when(eventoService).excluir(1L);

        mockMvc.perform(delete("/api/v1/eventos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveValidarCorpoNaAtualizacao() throws Exception {
        mockMvc.perform(put("/api/v1/eventos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "limiteParticipantes": -1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveFecharEvento() throws Exception {
        EventoResponse fechado = new EventoResponse(
                1L,
                "Workshop",
                "Descricao",
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 0),
                StatusEvento.FECHADO,
                com.example.eventhub.status.MotivoFechamento.MANUAL,
                new CategoriaResumoResponse(1L, "Tecnologia"),
                new LocalResumoResponse(1L, "Auditorio", "Joinville", "Rua A", 100),
                30,
                2,
                28
        );

        when(eventoService.fechar(1L)).thenReturn(fechado);

        mockMvc.perform(patch("/api/v1/eventos/1/fechar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"));
    }

    private EventoResponse eventoResponse() {
        return new EventoResponse(
                1L,
                "Workshop",
                "Descricao",
                LocalDate.now().plusDays(1),
                LocalTime.of(19, 0),
                StatusEvento.ABERTO,
                null,
                new CategoriaResumoResponse(1L, "Tecnologia"),
                new LocalResumoResponse(1L, "Auditorio", "Joinville", "Rua A", 100),
                30,
                0,
                30
        );
    }
}
