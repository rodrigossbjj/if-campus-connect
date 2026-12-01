package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.service.AtividadeService;
import io.github.rodrigossbjj.if_campus_connect.service.CategoriaService;
import io.github.rodrigossbjj.if_campus_connect.service.EventoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class HomePublicaController {

    private static final int TAMANHO_PAGINA = 6;

    private final EventoService eventoService;
    private final CategoriaService categoriaService;
    private final AtividadeService atividadeService;

    @GetMapping("/")
    public String inicio(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        int paginaSegura = Math.max(0, page);
        PageRequest pageable = PageRequest.of(paginaSegura, TAMANHO_PAGINA, Sort.by("dataInicio").ascending());
        Page<Evento> eventos = eventoService.listarPublicados(categoriaId, pageable);

        model.addAttribute("eventos", eventos);
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("categoriaId", categoriaId);
        return "index";
    }

    @GetMapping("/eventos/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        Evento evento = eventoService.buscarPublicoPorId(id);
        List<Atividade> atividades = atividadeService.listarPorEvento(id);

        Map<Long, Integer> vagasRestantes = new LinkedHashMap<>();
        for (Atividade atividade : atividades) {
            vagasRestantes.put(atividade.getId(), atividadeService.calcularVagasRestantes(atividade));
        }

        model.addAttribute("evento", evento);
        model.addAttribute("atividades", atividades);
        model.addAttribute("vagasRestantes", vagasRestantes);
        return "eventos/detalhes";
    }
}

