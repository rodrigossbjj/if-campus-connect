package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.dto.AtividadeForm;
import io.github.rodrigossbjj.if_campus_connect.dto.EventoForm;
import io.github.rodrigossbjj.if_campus_connect.model.Atividade;
import io.github.rodrigossbjj.if_campus_connect.model.Evento;
import io.github.rodrigossbjj.if_campus_connect.model.TipoAtividade;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.service.AtividadeService;
import io.github.rodrigossbjj.if_campus_connect.service.CategoriaService;
import io.github.rodrigossbjj.if_campus_connect.service.EventoService;
import io.github.rodrigossbjj.if_campus_connect.service.InscricaoService;
import io.github.rodrigossbjj.if_campus_connect.service.UsuarioService;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/organizador")
@RequiredArgsConstructor
public class OrganizadorController {

    private final EventoService eventoService;
    private final AtividadeService atividadeService;
    private final CategoriaService categoriaService;
    private final InscricaoService inscricaoService;
    private final UsuarioService usuarioService;

    @GetMapping("/eventos")
    public String meusEventos(Authentication authentication, Model model) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("eventos", eventoService.listarPorOrganizador(organizador.getId()));
        return "organizador/eventos";
    }

    @GetMapping("/eventos/novo")
    public String novoEvento(Model model) {
        model.addAttribute("eventoForm", new EventoForm());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "organizador/evento-form";
    }

    @PostMapping("/eventos")
    public String criarEvento(
            @Valid @ModelAttribute("eventoForm") EventoForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        try {
            eventoService.criar(mapearEvento(form), form.getCategoriaId(), organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Evento criado como rascunho!");
            return "redirect:/organizador/eventos";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
    }

    @GetMapping("/eventos/{id}/editar")
    public String editarEvento(@PathVariable Long id, Authentication authentication, Model model) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Evento evento = eventoService.buscarParaOrganizador(id, organizador.getId());

        EventoForm form = new EventoForm();
        form.setId(evento.getId());
        form.setTitulo(evento.getTitulo());
        form.setDescricao(evento.getDescricao());
        form.setLocal(evento.getLocal());
        form.setDataInicio(evento.getDataInicio());
        form.setDataFim(evento.getDataFim());
        form.setCategoriaId(evento.getCategoria().getId());

        model.addAttribute("eventoForm", form);
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "organizador/evento-form";
    }

    @PostMapping("/eventos/{id}/editar")
    public String atualizarEvento(
            @PathVariable Long id,
            @Valid @ModelAttribute("eventoForm") EventoForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        try {
            eventoService.atualizar(id, mapearEvento(form), form.getCategoriaId(), organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Evento atualizado com sucesso!");
            return "redirect:/organizador/eventos";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "organizador/evento-form";
        }
    }

    @PostMapping("/eventos/{id}/excluir")
    public String excluirEvento(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        eventoService.excluir(id, organizador.getId());
        redirectAttributes.addFlashAttribute("sucesso", "Evento excluído com sucesso.");
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/eventos/{id}/publicar")
    public String publicarEvento(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        try {
            eventoService.publicar(id, organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Evento publicado com sucesso!");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    @PostMapping("/eventos/{id}/encerrar")
    public String encerrarEvento(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        try {
            eventoService.encerrar(id, organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Evento encerrado com sucesso!");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/organizador/eventos";
    }

    @GetMapping("/eventos/{eventoId}/atividades")
    public String listarAtividades(@PathVariable Long eventoId, Authentication authentication, Model model) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Evento evento = eventoService.buscarParaOrganizador(eventoId, organizador.getId());

        model.addAttribute("evento", evento);
        model.addAttribute("atividades", atividadeService.listarPorEvento(eventoId));
        if (!model.containsAttribute("atividadeForm")) {
            model.addAttribute("atividadeForm", new AtividadeForm());
        }
        model.addAttribute("tiposAtividade", TipoAtividade.values());
        return "organizador/atividades";
    }

    @PostMapping("/eventos/{eventoId}/atividades")
    public String criarAtividade(
            @PathVariable Long eventoId,
            @Valid @ModelAttribute("atividadeForm") AtividadeForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Evento evento = eventoService.buscarParaOrganizador(eventoId, organizador.getId());

        if (bindingResult.hasErrors()) {
            model.addAttribute("evento", evento);
            model.addAttribute("atividades", atividadeService.listarPorEvento(eventoId));
            model.addAttribute("tiposAtividade", TipoAtividade.values());
            return "organizador/atividades";
        }
        try {
            atividadeService.criar(eventoId, mapearAtividade(form), organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Atividade adicionada com sucesso!");
            return "redirect:/organizador/eventos/" + eventoId + "/atividades";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("evento", evento);
            model.addAttribute("atividades", atividadeService.listarPorEvento(eventoId));
            model.addAttribute("tiposAtividade", TipoAtividade.values());
            return "organizador/atividades";
        }
    }

    @GetMapping("/atividades/{id}/editar")
    public String editarAtividade(@PathVariable Long id, Authentication authentication, Model model) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Atividade atividade = atividadeService.buscarParaOrganizador(id, organizador.getId());

        AtividadeForm form = new AtividadeForm();
        form.setId(atividade.getId());
        form.setTitulo(atividade.getTitulo());
        form.setTipo(atividade.getTipo());
        form.setMinistrante(atividade.getMinistrante());
        form.setInicio(atividade.getInicio());
        form.setFim(atividade.getFim());
        form.setCargaHoraria(atividade.getCargaHoraria());
        form.setVagas(atividade.getVagas());

        model.addAttribute("evento", atividade.getEvento());
        model.addAttribute("atividadeForm", form);
        model.addAttribute("tiposAtividade", TipoAtividade.values());
        return "organizador/atividade-form";
    }

    @PostMapping("/atividades/{id}/editar")
    public String atualizarAtividade(
            @PathVariable Long id,
            @Valid @ModelAttribute("atividadeForm") AtividadeForm form,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Atividade atividade = atividadeService.buscarParaOrganizador(id, organizador.getId());
        form.setId(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("evento", atividade.getEvento());
            model.addAttribute("tiposAtividade", TipoAtividade.values());
            return "organizador/atividade-form";
        }
        try {
            atividadeService.atualizar(id, mapearAtividade(form), organizador.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Atividade atualizada com sucesso!");
            return "redirect:/organizador/eventos/" + atividade.getEvento().getId() + "/atividades";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("evento", atividade.getEvento());
            model.addAttribute("tiposAtividade", TipoAtividade.values());
            return "organizador/atividade-form";
        }
    }

    @PostMapping("/atividades/{id}/excluir")
    public String excluirAtividade(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Atividade atividade = atividadeService.buscarParaOrganizador(id, organizador.getId());
        Long eventoId = atividade.getEvento().getId();
        atividadeService.excluir(id, organizador.getId());
        redirectAttributes.addFlashAttribute("sucesso", "Atividade excluída com sucesso.");
        return "redirect:/organizador/eventos/" + eventoId + "/atividades";
    }

    @GetMapping("/atividades/{id}/inscritos")
    public String listarInscritos(@PathVariable Long id, Authentication authentication, Model model) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        Atividade atividade = atividadeService.buscarParaOrganizador(id, organizador.getId());

        model.addAttribute("atividade", atividade);
        model.addAttribute("inscricoes", inscricaoService.listarInscritosPorAtividade(id, organizador.getId()));
        return "organizador/inscritos";
    }

    @PostMapping("/atividades/{id}/presencas")
    public String registrarPresencas(
            @PathVariable Long id,
            @RequestParam(value = "presentes", required = false) List<Long> presentes,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario organizador = usuarioService.buscarPorEmail(authentication.getName());
        inscricaoService.registrarPresencas(id, presentes, organizador.getId());
        redirectAttributes.addFlashAttribute("sucesso", "Presenças registradas com sucesso!");
        return "redirect:/organizador/atividades/" + id + "/inscritos";
    }

    private Evento mapearEvento(EventoForm form) {
        Evento evento = new Evento();
        evento.setTitulo(form.getTitulo());
        evento.setDescricao(form.getDescricao());
        evento.setLocal(form.getLocal());
        evento.setDataInicio(form.getDataInicio());
        evento.setDataFim(form.getDataFim());
        return evento;
    }

    private Atividade mapearAtividade(AtividadeForm form) {
        Atividade atividade = new Atividade();
        atividade.setTitulo(form.getTitulo());
        atividade.setTipo(form.getTipo());
        atividade.setMinistrante(form.getMinistrante());
        atividade.setInicio(form.getInicio());
        atividade.setFim(form.getFim());
        atividade.setCargaHoraria(form.getCargaHoraria());
        atividade.setVagas(form.getVagas());
        return atividade;
    }
}

