package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.service.CategoriaService;
import io.github.rodrigossbjj.if_campus_connect.service.EventoService;
import io.github.rodrigossbjj.if_campus_connect.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WebFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private EventoService eventoService;

    @Test
    void deveRenderizarPaginaInicialELoginECadastroPublicos() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("eventos", "categorias"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));

        mockMvc.perform(get("/cadastro"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/cadastro"));
    }

    @Test
    void deveCadastrarNovoParticipanteViaFormulario() throws Exception {
        mockMvc.perform(post("/cadastro")
                        .with(csrf())
                        .param("nome", "Novo Aluno")
                        .param("email", "novo.aluno@ifce.edu.br")
                        .param("senha", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "participante@ifce.edu.br", roles = "PARTICIPANTE")
    void deveRenderizarMinhasInscricoesParaParticipante() throws Exception {
        mockMvc.perform(get("/minhas-inscricoes"))
                .andExpect(status().isOk())
                .andExpect(view().name("participante/minhas-inscricoes"))
                .andExpect(model().attributeExists("inscricoes"));
    }

    @Test
    @WithMockUser(username = "organizador@ifce.edu.br", roles = "ORGANIZADOR")
    void deveRenderizarMeusEventosParaOrganizador() throws Exception {
        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().isOk())
                .andExpect(view().name("organizador/eventos"))
                .andExpect(model().attributeExists("eventos"));
    }

    @Test
    @WithMockUser(username = "outro.org@ifce.edu.br", roles = "ORGANIZADOR")
    void deveRetornar403QuandoOrganizadorTentarEditarEventoDeOutro() throws Exception {
        Usuario dono = usuarioService.buscarPorEmail("organizador@ifce.edu.br");
        usuarioService.cadastrarParticipante("Outro Org", "outro.org@ifce.edu.br", "123456");
        Categoria cat = categoriaService.listarTodas().get(0);

        Evento evento = new Evento();
        evento.setTitulo("Evento Privado");
        evento.setDescricao("Desc");
        evento.setLocal("Campus");
        evento.setDataInicio(LocalDate.now().plusDays(5));
        evento.setDataFim(LocalDate.now().plusDays(6));
        evento = eventoService.criar(evento, cat.getId(), dono.getId());

        mockMvc.perform(get("/organizador/eventos/" + evento.getId() + "/editar"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@ifce.edu.br", roles = "ADMIN")
    void devePermitirAdminAcessarPainelECriarCategoria() throws Exception {
        mockMvc.perform(get("/admin/painel"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/painel"));

        mockMvc.perform(post("/admin/categorias")
                        .with(csrf())
                        .param("nome", "Robótica"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/painel"));
    }
}

