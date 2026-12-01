package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Inscricao;
import io.github.rodrigossbjj.if_campus_connect.model.Perfil;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import io.github.rodrigossbjj.if_campus_connect.model.TipoAtividade;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class RepositoryIntegrationTest {

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private InscricaoRepository inscricaoRepository;

    @Test
    void deveCarregarPerfisDasMigrationsEPersistirFluxoCompleto() {
        Perfil participantePerfil = perfilRepository.findByNome("ROLE_PARTICIPANTE").orElseThrow();
        Perfil organizadorPerfil = perfilRepository.findByNome("ROLE_ORGANIZADOR").orElseThrow();

        Usuario organizador = new Usuario();
        organizador.setNome("Organizador Teste");
        organizador.setEmail("org@ifce.edu.br");
        organizador.setSenha("hash");
        organizador.getPerfis().add(organizadorPerfil);
        usuarioRepository.save(organizador);

        Usuario participante = new Usuario();
        participante.setNome("Participante Teste");
        participante.setEmail("part@ifce.edu.br");
        participante.setSenha("hash");
        participante.getPerfis().add(participantePerfil);
        usuarioRepository.save(participante);

        assertThat(usuarioRepository.existsByEmail("org@ifce.edu.br")).isTrue();
        assertThat(usuarioRepository.findByEmail("part@ifce.edu.br")).isPresent();

        Categoria categoria = categoriaRepository.save(new Categoria("Tecnologia"));
        assertThat(categoriaRepository.existsByNomeIgnoreCase("tecnologia")).isTrue();

        Evento evento = new Evento();
        evento.setTitulo("Semana de TI");
        evento.setDescricao("Evento acadêmico");
        evento.setLocal("Auditório Central");
        evento.setDataInicio(LocalDate.of(2026, 12, 10));
        evento.setDataFim(LocalDate.of(2026, 12, 12));
        evento.setStatus(StatusEvento.PUBLICADO);
        evento.setCategoria(categoria);
        evento.setOrganizador(organizador);
        eventoRepository.save(evento);

        Page<Evento> publicados = eventoRepository.findByStatus(StatusEvento.PUBLICADO, PageRequest.of(0, 10));
        assertThat(publicados.getTotalElements()).isEqualTo(1);
        assertThat(eventoRepository.findByStatusAndCategoriaId(StatusEvento.PUBLICADO, categoria.getId(), PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
        assertThat(eventoRepository.findByOrganizadorIdOrderByDataInicioDesc(organizador.getId())).hasSize(1);

        Atividade atividade = new Atividade();
        atividade.setTitulo("Spring Boot na Prática");
        atividade.setTipo(TipoAtividade.MINICURSO);
        atividade.setMinistrante("Prof. Corneli");
        atividade.setInicio(LocalDateTime.of(2026, 12, 10, 14, 0));
        atividade.setFim(LocalDateTime.of(2026, 12, 10, 17, 0));
        atividade.setCargaHoraria(3);
        atividade.setVagas(30);
        atividade.setEvento(evento);
        atividadeRepository.save(atividade);

        assertThat(atividadeRepository.findByEventoIdOrderByInicioAsc(evento.getId())).hasSize(1);

        Inscricao inscricao = new Inscricao();
        inscricao.setDataHora(LocalDateTime.now());
        inscricao.setPresente(true);
        inscricao.setUsuario(participante);
        inscricao.setAtividade(atividade);
        inscricaoRepository.saveAndFlush(inscricao);

        assertThat(inscricaoRepository.existsByUsuarioIdAndAtividadeId(participante.getId(), atividade.getId())).isTrue();
        assertThat(inscricaoRepository.countByAtividadeId(atividade.getId())).isEqualTo(1);
        assertThat(inscricaoRepository.findByUsuarioIdOrderByDataHoraDesc(participante.getId())).hasSize(1);
        assertThat(inscricaoRepository.findByAtividadeIdOrderByUsuarioNomeAsc(atividade.getId())).hasSize(1);
        List<Inscricao> presentes = inscricaoRepository.findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(participante.getId(), evento.getId());
        assertThat(presentes).hasSize(1);

        Inscricao duplicada = new Inscricao();
        duplicada.setDataHora(LocalDateTime.now());
        duplicada.setUsuario(participante);
        duplicada.setAtividade(atividade);
        assertThatThrownBy(() -> inscricaoRepository.saveAndFlush(duplicada))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

