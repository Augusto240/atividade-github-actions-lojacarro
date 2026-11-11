package br.org.edu.ifrn.lojacarro.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AutenticacaoIntegrationTest extends IntegracaoBase {

    @Test
    void cadastroPublicoIgnoraPerfilEnviadoECriaCliente() throws Exception {
        mvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Esperto", "email": "esperto@email.com", "senha": "senha123",
                                 "perfil": "ADMINISTRADOR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist());
    }

    @Test
    void loginDevolveTokenQueAbreRotaProtegida() throws Exception {
        String token = tokenAdmin();

        mvc.perform(get("/auth/eu").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("ADMINISTRADOR"));
    }

    @Test
    void loginComSenhaErradaDa401() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"admin@lojacarro.com\", \"senha\": \"chute\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rotaProtegidaSemTokenDa401() throws Exception {
        mvc.perform(get("/agendamentos/meus")).andExpect(status().isUnauthorized());
        mvc.perform(get("/admin/veiculos")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFalsoDa401() throws Exception {
        mvc.perform(get("/agendamentos/meus").header("Authorization", "Bearer token.inventado.aqui"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clienteEmRotaDeAdministradorDa403() throws Exception {
        String cliente = novoCliente("Joao");

        mvc.perform(get("/admin/agendamentos").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/vendas").header("Authorization", "Bearer " + cliente))
                .andExpect(status().isForbidden());
    }

    @Test
    void documentacaoDaApiEPublica() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/agendamentos']").exists());
    }
}
