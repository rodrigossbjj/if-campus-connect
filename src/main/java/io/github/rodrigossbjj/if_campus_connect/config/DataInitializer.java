package io.github.rodrigossbjj.if_campus_connect.config;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Perfil;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import io.github.rodrigossbjj.if_campus_connect.model.TipoAtividade;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.repository.AtividadeRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.CategoriaRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.EventoRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.PerfilRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Carga inicial idempotente de usuário ADMIN e dados de exemplo (RS07 e RT04).
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PerfilRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EventoRepository eventoRepository;
    private final AtividadeRepository atividadeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Perfil roleParticipante = buscarPerfil("ROLE_PARTICIPANTE");
        Perfil roleOrganizador = buscarPerfil("ROLE_ORGANIZADOR");
        Perfil roleAdmin = buscarPerfil("ROLE_ADMIN");

        Usuario admin = criarUsuario("Administrador EventIF", "admin@ifce.edu.br", "admin123", roleAdmin);
        Usuario organizador = criarUsuario("Organizador Exemplo", "organizador@ifce.edu.br", "org123", roleOrganizador);
        criarUsuario("Participante Exemplo", "participante@ifce.edu.br", "part123", roleParticipante);

        if (categoriaRepository.count() == 0) {
            Categoria catTecnologia = categoriaRepository.save(new Categoria("Tecnologia da Informação"));
            Categoria catExtensao = categoriaRepository.save(new Categoria("Extensão e Pesquisa"));

            Evento evento1 = new Evento();
            evento1.setTitulo("Semana de Tecnologia do IFCE");
            evento1.setDescricao("Palestras, minicursos e oficinas sobre desenvolvimento de software e inovação.");
            evento1.setLocal("Auditório Central - Campus Fortaleza");
            evento1.setDataInicio(LocalDate.now().plusDays(10));
            evento1.setDataFim(LocalDate.now().plusDays(12));
            evento1.setStatus(StatusEvento.PUBLICADO);
            evento1.setCategoria(catTecnologia);
            evento1.setOrganizador(organizador);
            eventoRepository.save(evento1);

            Atividade atv1 = new Atividade();
            atv1.setTitulo("Abertura: Arquitetura Web Moderna com Spring Boot");
            atv1.setTipo(TipoAtividade.PALESTRA);
            atv1.setMinistrante("Prof. Corneli Furtado");
            atv1.setInicio(LocalDateTime.now().plusDays(10).withHour(9).withMinute(0).withSecond(0).withNano(0));
            atv1.setFim(LocalDateTime.now().plusDays(10).withHour(11).withMinute(0).withSecond(0).withNano(0));
            atv1.setCargaHoraria(2);
            atv1.setVagas(100);
            atv1.setEvento(evento1);
            atividadeRepository.save(atv1);

            Atividade atv2 = new Atividade();
            atv2.setTitulo("Minicurso de Thymeleaf e Spring Security");
            atv2.setTipo(TipoAtividade.MINICURSO);
            atv2.setMinistrante("Equipe EventIF");
            atv2.setInicio(LocalDateTime.now().plusDays(11).withHour(14).withMinute(0).withSecond(0).withNano(0));
            atv2.setFim(LocalDateTime.now().plusDays(11).withHour(18).withMinute(0).withSecond(0).withNano(0));
            atv2.setCargaHoraria(4);
            atv2.setVagas(30);
            atv2.setEvento(evento1);
            atividadeRepository.save(atv2);

            Evento evento2 = new Evento();
            evento2.setTitulo("Jornada de Extensão e Inovação");
            evento2.setDescricao("Mostra de projetos acadêmicos, oficinas práticas e integração com a comunidade.");
            evento2.setLocal("Bloco de Extensão - Campus Fortaleza");
            evento2.setDataInicio(LocalDate.now().plusDays(20));
            evento2.setDataFim(LocalDate.now().plusDays(21));
            evento2.setStatus(StatusEvento.PUBLICADO);
            evento2.setCategoria(catExtensao);
            evento2.setOrganizador(organizador);
            eventoRepository.save(evento2);

            Atividade atv3 = new Atividade();
            atv3.setTitulo("Oficina de Projetos Comunitários");
            atv3.setTipo(TipoAtividade.OFICINA);
            atv3.setMinistrante("Coordenação de Extensão");
            atv3.setInicio(LocalDateTime.now().plusDays(20).withHour(10).withMinute(0).withSecond(0).withNano(0));
            atv3.setFim(LocalDateTime.now().plusDays(20).withHour(12).withMinute(0).withSecond(0).withNano(0));
            atv3.setCargaHoraria(2);
            atv3.setVagas(25);
            atv3.setEvento(evento2);
            atividadeRepository.save(atv3);
        }
    }

    private Perfil buscarPerfil(String nome) {
        return perfilRepository.findByNome(nome)
                .orElseThrow(() -> new IllegalStateException("Perfil obrigatório não encontrado: " + nome));
    }

    private Usuario criarUsuario(String nome, String email, String senhaPura, Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(senhaPura));
        usuario.setAtivo(true);
        usuario.getPerfis().add(perfil);
        return usuarioRepository.save(usuario);
    }
}

