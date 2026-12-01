package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.dto.CadastroUsuarioForm;
import io.github.rodrigossbjj.if_campus_connect.service.UsuarioService;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String exibirCadastro(Model model) {
        if (!model.containsAttribute("cadastroForm")) {
            model.addAttribute("cadastroForm", new CadastroUsuarioForm());
        }
        return "auth/cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(
            @Valid @ModelAttribute("cadastroForm") CadastroUsuarioForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/cadastro";
        }
        try {
            usuarioService.cadastrarParticipante(form.getNome(), form.getEmail(), form.getSenha());
            redirectAttributes.addFlashAttribute("sucesso", "Conta criada com sucesso! Faça login para continuar.");
            return "redirect:/login";
        } catch (RegraNegocioException ex) {
            model.addAttribute("erro", ex.getMessage());
            return "auth/cadastro";
        }
    }
}

