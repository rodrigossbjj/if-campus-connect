package io.github.rodrigossbjj.if_campus_connect.controller;

import io.github.rodrigossbjj.if_campus_connect.dto.CertificadoDto;
import io.github.rodrigossbjj.if_campus_connect.model.Usuario;
import io.github.rodrigossbjj.if_campus_connect.service.InscricaoService;
import io.github.rodrigossbjj.if_campus_connect.service.UsuarioService;
import io.github.rodrigossbjj.if_campus_connect.service.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ParticipanteController {

    private final InscricaoService inscricaoService;
    private final UsuarioService usuarioService;

    @PostMapping("/atividades/{atividadeId}/inscrever")
    public String inscrever(
            @PathVariable Long atividadeId,
            @org.springframework.web.bind.annotation.RequestParam Long eventoId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario participante = usuarioService.buscarPorEmail(authentication.getName());
        try {
            inscricaoService.inscrever(atividadeId, participante.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Inscrição realizada com sucesso!");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/eventos/" + eventoId;
    }

    @GetMapping("/minhas-inscricoes")
    public String minhasInscricoes(Authentication authentication, Model model) {
        Usuario participante = usuarioService.buscarPorEmail(authentication.getName());
        model.addAttribute("inscricoes", inscricaoService.listarMinhasInscricoes(participante.getId()));
        return "participante/minhas-inscricoes";
    }

    @PostMapping("/inscricoes/{inscricaoId}/cancelar")
    public String cancelar(
            @PathVariable Long inscricaoId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        Usuario participante = usuarioService.buscarPorEmail(authentication.getName());
        try {
            inscricaoService.cancelar(inscricaoId, participante.getId());
            redirectAttributes.addFlashAttribute("sucesso", "Inscrição cancelada com sucesso.");
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/minhas-inscricoes";
    }

    @GetMapping("/eventos/{eventoId}/certificado")
    public String certificado(
            @PathVariable Long eventoId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Usuario participante = usuarioService.buscarPorEmail(authentication.getName());
        try {
            CertificadoDto certificado = inscricaoService.gerarDadosCertificado(eventoId, participante.getId());
            model.addAttribute("certificado", certificado);
            return "participante/certificado";
        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/minhas-inscricoes";
        }
    }
}

