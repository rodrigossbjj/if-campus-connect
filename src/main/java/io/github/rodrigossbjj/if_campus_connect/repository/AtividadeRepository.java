package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    @Override
    @EntityGraph(attributePaths = {"evento", "evento.organizador"})
    Optional<Atividade> findById(Long id);

    List<Atividade> findByEventoIdOrderByInicioAsc(Long eventoId);
}

