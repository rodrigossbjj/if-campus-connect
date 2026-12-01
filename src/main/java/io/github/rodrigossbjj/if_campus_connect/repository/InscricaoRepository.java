package io.github.rodrigossbjj.if_campus_connect.repository;

import io.github.rodrigossbjj.if_campus_connect.model.Inscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    boolean existsByUsuarioIdAndAtividadeId(Long usuarioId, Long atividadeId);

    long countByAtividadeId(Long atividadeId);

    List<Inscricao> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);

    List<Inscricao> findByAtividadeIdOrderByUsuarioNomeAsc(Long atividadeId);

    List<Inscricao> findByUsuarioIdAndAtividadeEventoIdAndPresenteTrue(Long usuarioId, Long eventoId);
}

