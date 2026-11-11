package br.org.edu.ifrn.lojacarro.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GestaoVeiculoIntegrationTest extends IntegracaoBase {

    @Test
    void administradorEditaVeiculo() throws Exception {
        Integer id = novoVeiculo();

        mvc.perform(put("/admin/veiculos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"marca": "Honda", "modelo": "Civic Touring", "anoFabricacao": 2021, "anoModelo": 2022,
                                 "cor": "Preto", "quilometragem": 31000, "combustivel": "FLEX",
                                 "transmissao": "AUTOMATICA", "preco": 119900, "descricao": "Unico dono"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modelo").value("Civic Touring"))
                .andExpect(jsonPath("$.cor").value("Preto"));
    }

    @Test
    void edicaoComCampoVazioDa400ComOMotivo() throws Exception {
        Integer id = novoVeiculo();

        mvc.perform(put("/admin/veiculos/" + id)
                        .header("Authorization", "Bearer " + tokenAdmin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"marca\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void administradorAdicionaERemoveFotos() throws Exception {
        Integer id = novoVeiculo();
        String admin = tokenAdmin();

        String resposta = mvc.perform(multipart("/admin/veiculos/" + id + "/fotos").file(fotoPng())
                        .header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotos", hasSize(2)))
                .andReturn().getResponse().getContentAsString();
        Integer primeiraFoto = JsonPath.read(resposta, "$.fotos[0].id");

        mvc.perform(delete("/admin/veiculos/" + id + "/fotos/" + primeiraFoto).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fotos", hasSize(1)))
                .andExpect(jsonPath("$.fotos[0].principal").value(true));
    }

    @Test
    void administradorVeTodosEReativa() throws Exception {
        Integer id = novoVeiculo();
        String admin = tokenAdmin();
        mvc.perform(delete("/admin/veiculos/" + id).header("Authorization", "Bearer " + admin));

        mvc.perform(get("/admin/veiculos").param("situacao", "INATIVO").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/admin/veiculos/" + id).header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.situacao").value("INATIVO"));

        mvc.perform(patch("/admin/veiculos/" + id + "/reativar").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.situacao").value("DISPONIVEL"));
        mvc.perform(get("/veiculos/" + id)).andExpect(status().isOk());
    }

    @Test
    void imagemQueNaoExisteDa404() throws Exception {
        mvc.perform(get("/imagens/nao-existe.png")).andExpect(status().isNotFound());
    }
}
