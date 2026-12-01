package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtividadeRepository extends JpaRepository<Atividade, Long> {

    List<Atividade> findByEventoIdOrderByInicioAsc(Long eventoId);
}

