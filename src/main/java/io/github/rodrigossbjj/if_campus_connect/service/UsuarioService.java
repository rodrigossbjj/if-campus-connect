package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.model.Perfil;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.repository.PerfilRepository;
import io.github.rodrigossbjj.if_campus_connect.repository.UsuarioRepository;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RecursoNaoEncontradoException;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Cadastro público de conta com perfil ROLE_PARTICIPANTE (RF01, RN01, RS03).
     */
    @Transactional
    public Usuario cadastrarParticipante(String nome, String email, String senha) {
        String emailNormalizado = normalizarEmail(email);
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new RegraNegocioException("Já existe uma conta cadastrada com este e-mail.");
        }

        Perfil perfilParticipante = perfilRepository.findByNome("ROLE_PARTICIPANTE")
                .orElseThrow(() -> new IllegalStateException("Perfil ROLE_PARTICIPANTE não encontrado."));

        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setAtivo(true);
        usuario.getPerfis().add(perfilParticipante);

        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorEmail(String email) {
        String emailNormalizado = normalizarEmail(email);
        return usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAllByOrderByNomeAsc();
    }

    /**
     * Concede ou retira o perfil ROLE_ORGANIZADOR de um usuário (RF04).
     */
    @Transactional
    public Usuario alternarPerfilOrganizador(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);
        Perfil perfilOrganizador = perfilRepository.findByNome("ROLE_ORGANIZADOR")
                .orElseThrow(() -> new IllegalStateException("Perfil ROLE_ORGANIZADOR não encontrado."));

        if (usuario.getPerfis().contains(perfilOrganizador)) {
            usuario.getPerfis().remove(perfilOrganizador);
        } else {
            usuario.getPerfis().add(perfilOrganizador);
        }
        return usuarioRepository.save(usuario);
    }

    private String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}

