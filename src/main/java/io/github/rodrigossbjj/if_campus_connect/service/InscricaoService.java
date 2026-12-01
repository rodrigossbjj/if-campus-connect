package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.dto.CertificadoDto;
import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Inscricao;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.repository.InscricaoRepository;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RecursoNaoEncontradoException;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final AtividadeService atividadeService;
    private final EventoService eventoService;
    private final UsuarioService usuarioService;

    /**
     * Inscreve o participante autenticado em uma atividade (RF11, RN03, RN04, RN05).
     */
    @Transactional
    public Inscricao inscrever(Long atividadeId, Long usuarioId) {
        Atividade atividade = atividadeService.buscarPorId(atividadeId);
        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        if (atividade.getEvento().getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Só é possível se inscrever em atividades de eventos publicados.");
        }
        if (inscricaoRepository.existsByUsuarioIdAndAtividadeId(usuarioId, atividadeId)) {
            throw new RegraNegocioException("Você já está inscrito nesta atividade.");
        }
        validarConflitoHorario(usuarioId, atividade);
        if (inscricaoRepository.countByAtividadeId(atividadeId) >= atividade.getVagas()) {
            throw new RegraNegocioException("Não há mais vagas disponíveis para esta atividade.");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setDataHora(LocalDateTime.now());
        inscricao.setPresente(false);
        inscricao.setUsuario(usuario);
        inscricao.setAtividade(atividade);
        return inscricaoRepository.save(inscricao);
    }

    /**
     * Cancela a inscrição do participante autenticado antes do início da atividade (RF12, RN06, RS06).
     */
    @Transactional
    public void cancelar(Long inscricaoId, Long usuarioId) {
        Inscricao inscricao = inscricaoRepository.findById(inscricaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada."));

        if (!inscricao.getUsuario().getId().equals(usuarioId)) {
            throw new AccessDeniedException("Você só pode cancelar suas próprias inscrições.");
        }
        if (!LocalDateTime.now().isBefore(inscricao.getAtividade().getInicio())) {
            throw new RegraNegocioException("O cancelamento só é permitido antes do início da atividade.");
        }

        inscricaoRepository.delete(inscricao);
    }

    @Transactional(readOnly = true)
    public List<Inscricao> listarMinhasInscricoes(Long usuarioId) {
        return inscricaoRepository.findByUsuarioIdOrderByDataHoraDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<Inscricao> listarInscritosPorAtividade(Long atividadeId, Long organizadorId) {
        atividadeService.buscarParaOrganizador(atividadeId, organizadorId);
        return inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
    }

    /**
     * Registra a presença dos inscritos em uma atividade do organizador (RF08, RS05).
     */
    @Transactional
    public void registrarPresencas(Long atividadeId, List<Long> inscricoesPresentesIds, Long organizadorId) {
        atividadeService.buscarParaOrganizador(atividadeId, organizadorId);
        Set<Long> presentes = inscricoesPresentesIds == null ? Set.of() : new HashSet<>(inscricoesPresentesIds);

        List<Inscricao> inscricoes = inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividadeId);
        for (Inscricao inscricao : inscricoes) {
            inscricao.setPresente(presentes.contains(inscricao.getId()));
        }
        inscricaoRepository.saveAll(inscricoes);
    }

    /**
     * Gera os dados do certificado para evento ENCERRADO com presença em ao menos uma atividade (RF14, RN07).
     */
    @Transactional(readOnly = true)
    public CertificadoDto gerarDadosCertificado(Long eventoId, Long usuarioId) {
        Evento evento = eventoService.buscarPorId(eventoId);
        if (evento.getStatus() != StatusEvento.ENCERRADO) {
            throw new RegraNegocioException("O certificado só é emitido após o encerramento do evento.");
        }

        List<Inscricao> presencas = inscricaoRepository
                .findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(usuarioId, eventoId);
        if (presencas.isEmpty()) {
            throw new RegraNegocioException("Você não possui presença registrada em atividades deste evento.");
        }

        Usuario participante = usuarioService.buscarPorId(usuarioId);
        int cargaHorariaTotal = presencas.stream()
                .mapToInt(i -> i.getAtividade().getCargaHoraria())
                .sum();

        return new CertificadoDto(participante, evento, presencas, cargaHorariaTotal);
    }

    /**
     * Impede inscrição em atividades com horários sobrepostos (EX02).
     */
    private void validarConflitoHorario(Long usuarioId, Atividade novaAtividade) {
        List<Inscricao> inscricoesExistentes = inscricaoRepository.findByUsuarioIdOrderByDataHoraDesc(usuarioId);
        for (Inscricao existente : inscricoesExistentes) {
            Atividade outra = existente.getAtividade();
            boolean sobrepoe = novaAtividade.getInicio().isBefore(outra.getFim())
                    && novaAtividade.getFim().isAfter(outra.getInicio());
            if (sobrepoe) {
                throw new RegraNegocioException(
                        "Você já está inscrito em outra atividade com horário sobreposto: " + outra.getTitulo() + "."
                );
            }
        }
    }
}

