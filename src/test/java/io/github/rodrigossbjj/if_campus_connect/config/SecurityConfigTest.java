package io.github.rodrigossbjj.if_campus_connect.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void deveCarregarAdminComSenhaBCryptViaUserDetailsService() {
        UserDetails admin = userDetailsService.loadUserByUsername("admin@ifce.edu.br");
        assertThat(passwordEncoder.matches("admin123", admin.getPassword())).isTrue();
        assertThat(admin.getAuthorities()).extracting("authority").contains("ROLE_ADMIN");
    }

    @Test
    void deveRedirecionarParaLoginEmRotasAutenticadasQuandoAnonimo() throws Exception {
        mockMvc.perform(get("/minhas-inscricoes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "PARTICIPANTE")
    void deveNegarAcessoDeParticipanteEmRotasDeOrganizadorEAdmin() throws Exception {
        mockMvc.perform(get("/organizador/eventos"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ORGANIZADOR")
    void deveNegarAcessoDeOrganizadorEmRotasDeAdmin() throws Exception {
        mockMvc.perform(get("/admin/categorias"))
                .andExpect(status().isForbidden());
    }
}

