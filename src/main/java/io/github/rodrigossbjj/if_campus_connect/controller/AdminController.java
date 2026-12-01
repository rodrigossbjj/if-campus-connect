package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.dto.CategoriaForm;
import io.github.rodrigossbjj.if_campus_connect.service.CategoriaService;
import io.github.rodrigossbjj.if_campus_connect.service.UsuarioService;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CategoriaService categoriaService;
    private final UsuarioService usuarioService;

    @GetMapping({"/painel", "/categorias", "/usuarios"})
    public String painel(Model model) {
        if (!model.containsAttribute("categoriaForm")) {
            model.addAttribute("categoriaForm", new CategoriaForm());
        }
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/painel";
    }

    @PostMapping("/categorias")
    public String salvarCategoria(
            @Valid @ModelAttribute("categoriaForm") CategoriaForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            model.addAttribute("usuarios", usuarioService.listarTodos());
            return "admin/painel";
        }
        try {
            if (form.getId() == null) {
                categoriaService.criar(form.getNome());
                redirectAttributes.addFlashAttribute("sucesso", "Categoria criada com sucesso!");
            } else {
                categoriaService.atualizar(form.getId(), form.getNome());
                redirectAttributes.addFlashAttribute("sucesso", "Categoria atualizada com sucesso!");
            }
            return "redirect:/admin/painel";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            model.addAttribute("categorias", categoriaService.listarTodas());
            model.addAttribute("usuarios", usuarioService.listarTodos());
            return "admin/painel";
        }
    }

    @PostMapping("/categorias/{id}/excluir")
    public String excluirCategoria(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoriaService.excluir(id);
            redirectAttributes.addFlashAttribute("sucesso", "Categoria excluída com sucesso.");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/admin/painel";
    }

    @PostMapping("/usuarios/{id}/organizador")
    public String alternarOrganizador(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        usuarioService.alternarPerfilOrganizador(id);
        redirectAttributes.addFlashAttribute("sucesso", "Perfil de organizador atualizado com sucesso!");
        return "redirect:/admin/painel";
    }
}

