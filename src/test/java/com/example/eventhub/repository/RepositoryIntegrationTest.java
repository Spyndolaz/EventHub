package com.example.eventhub.repository;

import com.example.eventhub.model.Categoria;
import com.example.eventhub.model.Evento;
import com.example.eventhub.model.Inscricao;
import com.example.eventhub.model.Local;
import com.example.eventhub.model.Participante;
import com.example.eventhub.status.StatusEvento;
import com.example.eventhub.status.StatusInscricao;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private LocalRepository localRepository;
    @Autowired
    private ParticipanteRepository participanteRepository;
    @Autowired
    private EventoRepository eventoRepository;
    @Autowired
    private InscricaoRepository inscricaoRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void deveGarantirUnicidadeDeCpfEEmail() {
        Participante primeiro = participante("12345678901", "ana@example.com");
        participanteRepository.saveAndFlush(primeiro);

        Participante cpfDuplicado = participante("12345678901", "outra@example.com");
        assertThatThrownBy(() -> participanteRepository.saveAndFlush(cpfDuplicado))
                .isInstanceOf(DataIntegrityViolationException.class);

        Participante emailDuplicado = participante("98765432100", "ana@example.com");
        assertThatThrownBy(() -> participanteRepository.saveAndFlush(emailDuplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveGarantirUnicidadeDeHorarioNoMesmoLocal() {
        Categoria categoria = categoriaRepository.save(categoria());
        Local local = localRepository.save(local());
        LocalDate data = LocalDate.now().plusDays(5);

        eventoRepository.saveAndFlush(evento("Evento 1", categoria, local, data, LocalTime.of(9, 0)));

        assertThatThrownBy(() -> eventoRepository.saveAndFlush(
                evento("Evento 2", categoria, local, data, LocalTime.of(9, 0))
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveGarantirUnicaInscricaoPorParticipanteEEvento() {
        Categoria categoria = categoriaRepository.save(categoria());
        Local local = localRepository.save(local());
        Evento evento = eventoRepository.save(
                evento("Evento", categoria, local, LocalDate.now().plusDays(1), LocalTime.of(9, 0))
        );
        Participante participante = participanteRepository.save(
                participante("12345678901", "ana@example.com")
        );

        inscricaoRepository.saveAndFlush(inscricao(evento, participante, LocalDate.now()));

        assertThatThrownBy(() -> inscricaoRepository.saveAndFlush(
                inscricao(evento, participante, LocalDate.now())
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void naoDeveExcluirEventoComInscricoes() {
        Categoria categoria = categoriaRepository.save(categoria());
        Local local = localRepository.save(local());
        Evento evento = eventoRepository.save(
                evento("Evento", categoria, local, LocalDate.now().plusDays(1), LocalTime.of(9, 0))
        );
        Participante participante = participanteRepository.save(
                participante("12345678901", "ana@example.com")
        );
        inscricaoRepository.saveAndFlush(inscricao(evento, participante, LocalDate.now()));

        assertThatThrownBy(() -> {
            entityManager.createNativeQuery("delete from evento where id_evento = :id")
                    .setParameter("id", evento.getIdEvento())
                    .executeUpdate();
        }).isInstanceOf(jakarta.persistence.PersistenceException.class);
    }

    @Test
    void deveAgruparInscricoesPorAnoEMes() {
        Categoria categoria = categoriaRepository.save(categoria());
        Local local = localRepository.save(local());
        Evento evento2025 = eventoRepository.save(
                evento("Evento 2025", categoria, local, LocalDate.now().plusDays(1), LocalTime.of(9, 0))
        );
        Evento evento2026 = eventoRepository.save(
                evento("Evento 2026", categoria, local, LocalDate.now().plusDays(2), LocalTime.of(9, 0))
        );

        Participante ana = participanteRepository.save(
                participante("12345678901", "ana@example.com")
        );
        Participante bruno = participanteRepository.save(
                participante("23456789012", "bruno@example.com")
        );

        inscricaoRepository.saveAndFlush(new Inscricao(
                null,
                LocalDate.of(2025, 1, 10),
                StatusInscricao.ATIVA,
                ana,
                evento2025
        ));
        inscricaoRepository.saveAndFlush(new Inscricao(
                null,
                LocalDate.of(2026, 1, 10),
                StatusInscricao.CANCELADA,
                bruno,
                evento2026
        ));

        List<Object[]> resultado = inscricaoRepository.inscricoesPorMes(StatusInscricao.ATIVA);

        assertThat(resultado).hasSize(2);
        assertThat(((Number) resultado.get(0)[0]).intValue()).isEqualTo(2025);
        assertThat(((Number) resultado.get(0)[1]).intValue()).isEqualTo(1);
        assertThat(((Number) resultado.get(0)[2]).longValue()).isEqualTo(1L);
        assertThat(((Number) resultado.get(1)[0]).intValue()).isEqualTo(2026);
        assertThat(((Number) resultado.get(1)[2]).longValue()).isEqualTo(1L);
        assertThat(((Number) resultado.get(1)[3]).longValue()).isZero();
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setNome("Tecnologia");
        categoria.setDescricao("Eventos de tecnologia");
        return categoria;
    }

    private Local local() {
        Local local = new Local();
        local.setNome("Auditorio");
        local.setCidade("Joinville");
        local.setEndereco("Rua A, 1");
        local.setCapacidadeMaxima(100);
        return local;
    }

    private Participante participante(String cpf, String email) {
        Participante participante = new Participante();
        participante.setNome("Participante");
        participante.setCpf(cpf);
        participante.setEmail(email);
        participante.setTelefone("47999990000");
        return participante;
    }

    private Evento evento(
            String nome,
            Categoria categoria,
            Local local,
            LocalDate data,
            LocalTime horario
    ) {
        Evento evento = new Evento();
        evento.setNome(nome);
        evento.setData(data);
        evento.setHorario(horario);
        evento.setLimiteParticipantes(10);
        evento.setStatus(StatusEvento.ABERTO);
        evento.setCategoria(categoria);
        evento.setLocal(local);
        return evento;
    }

    private Inscricao inscricao(
            Evento evento,
            Participante participante,
            LocalDate data
    ) {
        Inscricao inscricao = new Inscricao();
        inscricao.setDataInscricao(data);
        inscricao.setStatus(StatusInscricao.ATIVA);
        inscricao.setEvento(evento);
        inscricao.setParticipante(participante);
        return inscricao;
    }
}
