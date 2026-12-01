package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    @Override
    @EntityGraph(attributePaths = {"categoria", "organizador"})
    Optional<Evento> findById(Long id);

    @EntityGraph(attributePaths = {"categoria", "organizador"})
    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    @EntityGraph(attributePaths = {"categoria", "organizador"})
    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    @EntityGraph(attributePaths = {"categoria"})
    List<Evento> findByOrganizadorIdOrderByDataInicioDesc(Long organizadorId);
}

