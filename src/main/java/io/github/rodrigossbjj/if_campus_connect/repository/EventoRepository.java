package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.StatusEvento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    Page<Evento> findByStatus(StatusEvento status, Pageable pageable);

    Page<Evento> findByStatusAndCategoriaId(StatusEvento status, Long categoriaId, Pageable pageable);

    List<Evento> findByOrganizadorIdOrderByDataInicioDesc(Long organizadorId);
}

