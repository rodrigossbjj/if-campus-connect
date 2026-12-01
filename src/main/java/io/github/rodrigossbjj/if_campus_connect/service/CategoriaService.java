package io.github.rodrigossbjj.if_campus_connect.service;

import io.github.rodrigossbjj.if_campus_connect.model.Categoria;
import io.github.rodrigossbjj.if_campus_connect.repository.CategoriaRepository;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RecursoNaoEncontradoException;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada."));
    }

    @Transactional
    public Categoria criar(String nome) {
        String nomeLimpo = nome.trim();
        if (categoriaRepository.existsByNomeIgnoreCase(nomeLimpo)) {
            throw new RegraNegocioException("Já existe uma categoria com este nome.");
        }
        return categoriaRepository.save(new Categoria(nomeLimpo));
    }

    @Transactional
    public Categoria atualizar(Long id, String nome) {
        Categoria categoria = buscarPorId(id);
        String nomeLimpo = nome.trim();
        if (!categoria.getNome().equalsIgnoreCase(nomeLimpo)
                && categoriaRepository.existsByNomeIgnoreCase(nomeLimpo)) {
            throw new RegraNegocioException("Já existe uma categoria com este nome.");
        }
        categoria.setNome(nomeLimpo);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);
        if (!categoria.getEventos().isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir uma categoria que possui eventos vinculados.");
        }
        categoriaRepository.delete(categoria);
    }
}

