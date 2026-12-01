package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.repository.AtividadeRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.InscricaoRepository;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RecursoNaoEncontradoException;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AtividadeService {

    private final AtividadeRepository atividadeRepository;
    private final InscricaoRepository inscricaoRepository;
    private final EventoService eventoService;

    @Transactional(readOnly = true)
    public List<Atividade> listarPorEvento(Long eventoId) {
        return atividadeRepository.findByEventoIdOrderByInicioAsc(eventoId);
    }

    @Transactional(readOnly = true)
    public Atividade buscarPorId(Long id) {
        return atividadeRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atividade não encontrada."));
    }

    /**
     * Garante que apenas o organizador dono do evento possa gerenciar suas atividades (RS05).
     */
    @Transactional(readOnly = true)
    public Atividade buscarParaOrganizador(Long atividadeId, Long organizadorId) {
        Atividade atividade = buscarPorId(atividadeId);
        if (!atividade.getEvento().getOrganizador().getId().equals(organizadorId)) {
            throw new AccessDeniedException("Você não tem permissão para acessar ou alterar esta atividade.");
        }
        return atividade;
    }

    @Transactional
    public Atividade criar(Long eventoId, Atividade atividade, Long organizadorId) {
        Evento evento = eventoService.buscarParaOrganizador(eventoId, organizadorId);
        validarHorarioAtividade(atividade.getInicio(), atividade.getFim(), evento);
        atividade.setEvento(evento);
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public Atividade atualizar(Long atividadeId, Atividade dados, Long organizadorId) {
        Atividade atividade = buscarParaOrganizador(atividadeId, organizadorId);
        validarHorarioAtividade(dados.getInicio(), dados.getFim(), atividade.getEvento());

        atividade.setTitulo(dados.getTitulo());
        atividade.setTipo(dados.getTipo());
        atividade.setMinistrante(dados.getMinistrante());
        atividade.setInicio(dados.getInicio());
        atividade.setFim(dados.getFim());
        atividade.setCargaHoraria(dados.getCargaHoraria());
        atividade.setVagas(dados.getVagas());
        return atividadeRepository.save(atividade);
    }

    @Transactional
    public void excluir(Long atividadeId, Long organizadorId) {
        Atividade atividade = buscarParaOrganizador(atividadeId, organizadorId);
        atividadeRepository.delete(atividade);
    }

    @Transactional(readOnly = true)
    public int calcularVagasRestantes(Atividade atividade) {
        long inscritos = inscricaoRepository.countByAtividadeId(atividade.getId());
        return Math.max(0, atividade.getVagas() - (int) inscritos);
    }

    private void validarHorarioAtividade(LocalDateTime inicio, LocalDateTime fim, Evento evento) {
        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new RegraNegocioException("O horário de término da atividade deve ser posterior ao horário de início.");
        }
        LocalDate dataInicioAtividade = inicio.toLocalDate();
        LocalDate dataFimAtividade = fim.toLocalDate();
        if (dataInicioAtividade.isBefore(evento.getDataInicio()) || dataFimAtividade.isAfter(evento.getDataFim())) {
            throw new RegraNegocioException("A atividade deve ocorrer dentro do período do evento.");
        }
    }
}

