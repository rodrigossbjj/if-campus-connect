package io.github.rodrigossbjj.if_campus_connect.dto;

import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.Inscricao;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;

import java.util.List;

/**
 * Dados consolidados para exibição do certificado imprimível de um participante (RF14).
 */
public record CertificadoDto(
        Usuario participante,
        Evento evento,
        List<Inscricao> presencas,
        int cargaHorariaTotal
) {
}

