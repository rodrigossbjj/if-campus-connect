package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.repository.EventoRepository;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RecursoNaoEncontradoException;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepository;
    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public Page<Evento> listarPublicados(Long categoriaId, Pageable pageable) {
        if (categoriaId != null) {
            return eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoriaId, pageable);
        }
        return eventoRepository.findByStatus(StatusEvento.PUBLICADO, pageable);
    }

    @Transactional(readOnly = true)
    public Evento buscarPublicoPorId(Long id) {
        Evento evento = buscarPorId(id);
        if (evento.getStatus() == StatusEvento.RASCUNHO) {
            throw new RecursoNaoEncontradoException("Evento não encontrado.");
        }
        return evento;
    }

    @Transactional(readOnly = true)
    public List<Evento> listarPorOrganizador(Long organizadorId) {
        return eventoRepository.findByOrganizadorIdOrderByDataInicioDesc(organizadorId);
    }

    /**
     * Garante que apenas o organizador dono do evento possa visualizá-lo/alterá-lo na área restrita (RS05).
     */
    @Transactional(readOnly = true)
    public Evento buscarParaOrganizador(Long eventoId, Long organizadorId) {
        Evento evento = buscarPorId(eventoId);
        if (!evento.getOrganizador().getId().equals(organizadorId)) {
            throw new AccessDeniedException("Você não tem permissão para acessar ou alterar este evento.");
        }
        return evento;
    }

    @Transactional
    public Evento criar(Evento evento, Long categoriaId, Long organizadorId) {
        validarDatasEvento(evento.getDataInicio(), evento.getDataFim());
        Categoria categoria = categoriaService.buscarPorId(categoriaId);
        Usuario organizador = usuarioService.buscarPorId(organizadorId);

        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        evento.setStatus(StatusEvento.RASCUNHO);
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento atualizar(Long eventoId, Evento dados, Long categoriaId, Long organizadorId) {
        Evento evento = buscarParaOrganizador(eventoId, organizadorId);
        validarDatasEvento(dados.getDataInicio(), dados.getDataFim());
        Categoria categoria = categoriaService.buscarPorId(categoriaId);

        evento.setTitulo(dados.getTitulo());
        evento.setDescricao(dados.getDescricao());
        evento.setLocal(dados.getLocal());
        evento.setDataInicio(dados.getDataInicio());
        evento.setDataFim(dados.getDataFim());
        evento.setCategoria(categoria);
        return eventoRepository.save(evento);
    }

    @Transactional
    public void excluir(Long eventoId, Long organizadorId) {
        Evento evento = buscarParaOrganizador(eventoId, organizadorId);
        eventoRepository.delete(evento);
    }

    @Transactional
    public Evento publicar(Long eventoId, Long organizadorId) {
        Evento evento = buscarParaOrganizador(eventoId, organizadorId);
        if (evento.getStatus() != StatusEvento.RASCUNHO) {
            throw new RegraNegocioException("Apenas eventos em rascunho podem ser publicados.");
        }
        evento.setStatus(StatusEvento.PUBLICADO);
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento encerrar(Long eventoId, Long organizadorId) {
        Evento evento = buscarParaOrganizador(eventoId, organizadorId);
        if (evento.getStatus() != StatusEvento.PUBLICADO) {
            throw new RegraNegocioException("Apenas eventos publicados podem ser encerrados.");
        }
        evento.setStatus(StatusEvento.ENCERRADO);
        return eventoRepository.save(evento);
    }

    @Transactional(readOnly = true)
    public Evento buscarPorId(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado."));
    }

    private void validarDatasEvento(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null || dataFim.isBefore(dataInicio)) {
            throw new RegraNegocioException("A data de término do evento deve ser igual ou posterior à data de início.");
        }
    }
}

