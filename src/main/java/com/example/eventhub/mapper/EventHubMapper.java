package com.example.eventhub.mapper;

import com.example.eventhub.dto.categoria.CategoriaResumoResponse;
import com.example.eventhub.dto.evento.EventoResponse;
import com.example.eventhub.dto.evento.EventoResumoResponse;
import com.example.eventhub.dto.inscricao.InscricaoResponse;
import com.example.eventhub.dto.local.LocalResumoResponse;
import com.example.eventhub.dto.participante.ParticipanteResumoResponse;
import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Inscricao;
import com.example.eventhub.model.Local;
import com.example.eventhub.model.Participante;
import org.springframework.stereotype.Component;

@Component
public class EventHubMapper {

    public CategoriaResumoResponse toCategoriaResumo(Categoria categoria) {
        return new CategoriaResumoResponse(categoria.getIdCategoria(), categoria.getNome());
    }

    public LocalResumoResponse toLocalResumo(Local local) {
        return new LocalResumoResponse(
                local.getIdLocal(),
                local.getNome(),
                local.getCidade(),
                local.getEndereco(),
                local.getCapacidadeMaxima()
        );
    }

    public ParticipanteResumoResponse toParticipanteResumo(Participante participante) {
        return new ParticipanteResumoResponse(
                participante.getIdParticipante(),
                participante.getNome(),
                participante.getCpf(),
                participante.getEmail()
        );
    }

    public EventoResumoResponse toEventoResumo(Evento evento) {
        return new EventoResumoResponse(
                evento.getIdEvento(),
                evento.getNome(),
                evento.getData(),
                evento.getHorario(),
                evento.getStatus()
        );
    }

    public EventoResponse toEventoResponse(Evento evento, long inscricoesAtivas) {
        int limite = evento.getLimiteParticipantes() == null
                ? 0
                : evento.getLimiteParticipantes();
        long vagasRestantes = Math.max(0, limite - inscricoesAtivas);

        return new EventoResponse(
                evento.getIdEvento(),
                evento.getNome(),
                evento.getDescricao(),
                evento.getData(),
                evento.getHorario(),
                evento.getStatus(),
                evento.getMotivoFechamento(),
                toCategoriaResumo(evento.getCategoria()),
                toLocalResumo(evento.getLocal()),
                evento.getLimiteParticipantes(),
                inscricoesAtivas,
                vagasRestantes
        );
    }

    public InscricaoResponse toInscricaoResponse(Inscricao inscricao) {
        return new InscricaoResponse(
                inscricao.getIdInscricao(),
                inscricao.getDataInscricao(),
                inscricao.getStatus(),
                toParticipanteResumo(inscricao.getParticipante()),
                toEventoResumo(inscricao.getEvento())
        );
    }
}
