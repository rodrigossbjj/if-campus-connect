package io.github.rodrigossbjj.if_campus_connect.dto;

import io.github.rodrigossbjj.if_campus_connect.model.TipoAtividade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class AtividadeForm {

    private Long id;

    @NotBlank(message = "O título é obrigatório.")
    @Size(max = 150, message = "O título deve ter no máximo 150 caracteres.")
    private String titulo;

    @NotNull(message = "O tipo da atividade é obrigatório.")
    private TipoAtividade tipo;

    @NotBlank(message = "O ministrante é obrigatório.")
    @Size(max = 120, message = "O ministrante deve ter no máximo 120 caracteres.")
    private String ministrante;

    @NotNull(message = "O horário de início é obrigatório.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime inicio;

    @NotNull(message = "O horário de término é obrigatório.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fim;

    @NotNull(message = "A carga horária é obrigatória.")
    @Positive(message = "A carga horária deve ser maior que zero.")
    private Integer cargaHoraria;

    @NotNull(message = "O número de vagas é obrigatório.")
    @Positive(message = "O número de vagas deve ser maior que zero.")
    private Integer vagas;
}

