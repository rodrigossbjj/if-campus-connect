package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.dto.CertificadoDto;
import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Inscricao;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import io.github.rodrigossbjj.if_campus_connect.model.TipoAtividade;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class ServiceBusinessRulesTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private EventoService eventoService;

    @Autowired
    private AtividadeService atividadeService;

    @Autowired
    private InscricaoService inscricaoService;

    @Test
    void deveImpedirEmailDuplicadoNoCadastro_RN01() {
        usuarioService.cadastrarParticipante("Maria", "maria@ifce.edu.br", "123456");

        assertThatThrownBy(() -> usuarioService.cadastrarParticipante("Maria 2", "MARIA@ifce.edu.br", "123456"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void deveValidarDatasDeEventoEAtividade_RN02_eControleDeDono_RS05() {
        Usuario org1 = usuarioService.buscarPorEmail("organizador@ifce.edu.br");
        Usuario org2 = usuarioService.cadastrarParticipante("Outro Org", "org2@ifce.edu.br", "123456");
        Categoria categoria = categoriaService.listarTodas().get(0);

        Evento eventoInvalido = new Evento();
        eventoInvalido.setTitulo("Evento Inválido");
        eventoInvalido.setDescricao("Desc");
        eventoInvalido.setLocal("Sala 1");
        eventoInvalido.setDataInicio(LocalDate.of(2026, 12, 10));
        eventoInvalido.setDataFim(LocalDate.of(2026, 12, 9));

        assertThatThrownBy(() -> eventoService.criar(eventoInvalido, categoria.getId(), org1.getId()))
                .isInstanceOf(RegraNegocioException.class);

        Evento eventoValido = new Evento();
        eventoValido.setTitulo("Evento Válido");
        eventoValido.setDescricao("Desc");
        eventoValido.setLocal("Sala 1");
        eventoValido.setDataInicio(LocalDate.of(2026, 12, 10));
        eventoValido.setDataFim(LocalDate.of(2026, 12, 12));
        Evento salvo = eventoService.criar(eventoValido, categoria.getId(), org1.getId());
        assertThat(salvo.getStatus()).isEqualTo(StatusEvento.RASCUNHO);

        // RS05: outro organizador não pode alterar evento alheio -> 403
        assertThatThrownBy(() -> eventoService.buscarParaOrganizador(salvo.getId(), org2.getId()))
                .isInstanceOf(AccessDeniedException.class);

        // RN02: atividade fora do período do evento
        Atividade foraDoPeriodo = new Atividade();
        foraDoPeriodo.setTitulo("Fora");
        foraDoPeriodo.setTipo(TipoAtividade.PALESTRA);
        foraDoPeriodo.setMinistrante("Prof");
        foraDoPeriodo.setInicio(LocalDateTime.of(2026, 12, 13, 10, 0));
        foraDoPeriodo.setFim(LocalDateTime.of(2026, 12, 13, 12, 0));
        foraDoPeriodo.setCargaHoraria(2);
        foraDoPeriodo.setVagas(10);

        assertThatThrownBy(() -> atividadeService.criar(salvo.getId(), foraDoPeriodo, org1.getId()))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void deveValidarInscricaoCancelamentoECertificado_RN03_a_RN07_e_RS06() {
        Usuario org = usuarioService.buscarPorEmail("organizador@ifce.edu.br");
        Usuario part1 = usuarioService.buscarPorEmail("participante@ifce.edu.br");
        Usuario part2 = usuarioService.cadastrarParticipante("Outro Part", "part2@ifce.edu.br", "123456");
        Categoria categoria = categoriaService.listarTodas().get(0);

        Evento evento = new Evento();
        evento.setTitulo("Congresso IF");
        evento.setDescricao("Descrição");
        evento.setLocal("Campus");
        evento.setDataInicio(LocalDate.now().plusDays(1));
        evento.setDataFim(LocalDate.now().plusDays(3));
        evento = eventoService.criar(evento, categoria.getId(), org.getId());

        Atividade atividade = new Atividade();
        atividade.setTitulo("Oficina Java");
        atividade.setTipo(TipoAtividade.OFICINA);
        atividade.setMinistrante("Prof");
        atividade.setInicio(LocalDateTime.now().plusDays(2).withHour(14).withMinute(0));
        atividade.setFim(LocalDateTime.now().plusDays(2).withHour(16).withMinute(0));
        atividade.setCargaHoraria(2);
        atividade.setVagas(1);
        atividade = atividadeService.criar(evento.getId(), atividade, org.getId());

        Long atividadeId = atividade.getId();
        Long eventoId = evento.getId();

        // RN03: evento em RASCUNHO não aceita inscrição
        assertThatThrownBy(() -> inscricaoService.inscrever(atividadeId, part1.getId()))
                .isInstanceOf(RegraNegocioException.class);

        eventoService.publicar(eventoId, org.getId());

        Inscricao inscricao = inscricaoService.inscrever(atividadeId, part1.getId());

        // RN04: não pode inscrever duas vezes
        assertThatThrownBy(() -> inscricaoService.inscrever(atividadeId, part1.getId()))
                .isInstanceOf(RegraNegocioException.class);

        // RN05: vagas esgotadas (vagas = 1)
        assertThatThrownBy(() -> inscricaoService.inscrever(atividadeId, part2.getId()))
                .isInstanceOf(RegraNegocioException.class);

        // RS06: outro participante não pode cancelar inscrição alheia -> 403
        assertThatThrownBy(() -> inscricaoService.cancelar(inscricao.getId(), part2.getId()))
                .isInstanceOf(AccessDeniedException.class);

        // RN07: certificado não existe antes de encerrar
        assertThatThrownBy(() -> inscricaoService.gerarDadosCertificado(eventoId, part1.getId()))
                .isInstanceOf(RegraNegocioException.class);

        inscricaoService.registrarPresencas(atividadeId, List.of(inscricao.getId()), org.getId());
        eventoService.encerrar(eventoId, org.getId());

        CertificadoDto certificado = inscricaoService.gerarDadosCertificado(eventoId, part1.getId());
        assertThat(certificado.cargaHorariaTotal()).isEqualTo(2);
        assertThat(certificado.presencas()).hasSize(1);
    }

    @Test
    void deveImpedirInscricaoEmAtividadesComHorariosSobrepostos_EX02() {
        Usuario org = usuarioService.buscarPorEmail("organizador@ifce.edu.br");
        Usuario participante = usuarioService.cadastrarParticipante("Aluno EX02", "ex02@ifce.edu.br", "123456");
        Categoria categoria = categoriaService.listarTodas().get(0);

        Evento evento = new Evento();
        evento.setTitulo("Evento Conflito");
        evento.setDescricao("Descrição");
        evento.setLocal("Campus");
        evento.setDataInicio(LocalDate.now().plusDays(5));
        evento.setDataFim(LocalDate.now().plusDays(6));
        evento = eventoService.criar(evento, categoria.getId(), org.getId());
        eventoService.publicar(evento.getId(), org.getId());

        Atividade atv1 = new Atividade();
        atv1.setTitulo("Atividade 14h-16h");
        atv1.setTipo(TipoAtividade.PALESTRA);
        atv1.setMinistrante("Prof. A");
        atv1.setInicio(LocalDateTime.now().plusDays(5).withHour(14).withMinute(0));
        atv1.setFim(LocalDateTime.now().plusDays(5).withHour(16).withMinute(0));
        atv1.setCargaHoraria(2);
        atv1.setVagas(20);
        atv1 = atividadeService.criar(evento.getId(), atv1, org.getId());

        Atividade atvSobreposta = new Atividade();
        atvSobreposta.setTitulo("Atividade 15h-17h");
        atvSobreposta.setTipo(TipoAtividade.OFICINA);
        atvSobreposta.setMinistrante("Prof. B");
        atvSobreposta.setInicio(LocalDateTime.now().plusDays(5).withHour(15).withMinute(0));
        atvSobreposta.setFim(LocalDateTime.now().plusDays(5).withHour(17).withMinute(0));
        atvSobreposta.setCargaHoraria(2);
        atvSobreposta.setVagas(20);
        atvSobreposta = atividadeService.criar(evento.getId(), atvSobreposta, org.getId());

        Atividade atvAdjacente = new Atividade();
        atvAdjacente.setTitulo("Atividade 16h-18h");
        atvAdjacente.setTipo(TipoAtividade.MINICURSO);
        atvAdjacente.setMinistrante("Prof. C");
        atvAdjacente.setInicio(LocalDateTime.now().plusDays(5).withHour(16).withMinute(0));
        atvAdjacente.setFim(LocalDateTime.now().plusDays(5).withHour(18).withMinute(0));
        atvAdjacente.setCargaHoraria(2);
        atvAdjacente.setVagas(20);
        atvAdjacente = atividadeService.criar(evento.getId(), atvAdjacente, org.getId());

        inscricaoService.inscrever(atv1.getId(), participante.getId());

        Long sobrepostaId = atvSobreposta.getId();
        assertThatThrownBy(() -> inscricaoService.inscrever(sobrepostaId, participante.getId()))
                .isInstanceOf(RegraNegocioException.class);

        // Horário adjacente (término 16h == início 16h) deve ser permitido
        Inscricao inscricaoAdjacente = inscricaoService.inscrever(atvAdjacente.getId(), participante.getId());
        assertThat(inscricaoAdjacente.getId()).isNotNull();
    }
}

