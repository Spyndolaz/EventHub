package com.example.eventhub.dto.dashboard;

import com.example.eventhub.dto.categoria.CategoriaResumoResponse;
import com.example.eventhub.dto.evento.EventoResponse;

import java.util.List;

public record DashboardResponse(
        long totalEventos,
        long totalParticipantes,
        long totalInscricoes,
        long totalInscricoesAtivas,
        long totalInscricoesCanceladas,
        List<EventoResponse> eventosHoje,
        List<EventoResponse> eventosFuturos,
        EventoResponse eventoMaisPopular,
        CategoriaResumoResponse categoriaMaisUtilizada,
        List<ParticipantesPorEventoResponse> participantesPorEvento,
        List<InscricoesPorMesResponse> inscricoesPorMes
) {
}
