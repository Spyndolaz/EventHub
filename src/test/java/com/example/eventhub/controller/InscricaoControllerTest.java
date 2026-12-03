package com.example.eventhub.controller;

import com.example.eventhub.dto.evento.EventoResumoResponse;
import com.example.eventhub.dto.inscricao.InscricaoResponse;
import com.example.eventhub.dto.participante.ParticipanteResumoResponse;
import com.example.eventhub.exception.EventoLotadoException;
import com.example.eventhub.service.InscricaoService;
import com.example.eventhub.status.StatusEvento;
import com.example.eventhub.status.StatusInscricao;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = InscricaoController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class InscricaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InscricaoService inscricaoService;

    @Test
    void deveCriarInscricaoComStatus201() throws Exception {
        when(inscricaoService.cadastrar(any())).thenReturn(inscricaoResponse());

        mockMvc.perform(post("/api/v1/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"participanteId": 1, "eventoId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ATIVA"));
    }

    @Test
    void deveRetornar400QuandoIdsAusentes() throws Exception {
        mockMvc.perform(post("/api/v1/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.participanteId").exists())
                .andExpect(jsonPath("$.fieldErrors.eventoId").exists());
    }

    @Test
    void deveRetornar409QuandoEventoEstaLotado() throws Exception {
        when(inscricaoService.cadastrar(any()))
                .thenThrow(new EventoLotadoException("Evento sem vagas disponiveis"));

        mockMvc.perform(post("/api/v1/inscricoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"participanteId": 1, "eventoId": 1}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveCancelarInscricao() throws Exception {
        InscricaoResponse cancelada = new InscricaoResponse(
                1L,
                LocalDate.now(),
                StatusInscricao.CANCELADA,
                new ParticipanteResumoResponse(1L, "Ana", "12345678901", "ana@example.com"),
                new EventoResumoResponse(
                        1L,
                        "Workshop",
                        LocalDate.now().plusDays(1),
                        LocalTime.of(19, 0),
                        StatusEvento.ABERTO
                )
        );

        when(inscricaoService.cancelarInscricao(1L)).thenReturn(cancelada);

        mockMvc.perform(patch("/api/v1/inscricoes/1/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"));
    }

    private InscricaoResponse inscricaoResponse() {
        return new InscricaoResponse(
                1L,
                LocalDate.now(),
                StatusInscricao.ATIVA,
                new ParticipanteResumoResponse(1L, "Ana", "12345678901", "ana@example.com"),
                new EventoResumoResponse(
                        1L,
                        "Workshop",
                        LocalDate.now().plusDays(1),
                        LocalTime.of(19, 0),
                        StatusEvento.ABERTO
                )
        );
    }
}
