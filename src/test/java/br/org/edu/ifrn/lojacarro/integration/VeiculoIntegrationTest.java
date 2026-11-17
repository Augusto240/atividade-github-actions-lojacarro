package br.org.edu.ifrn.lojacarro.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class VeiculoIntegrationTest extends IntegracaoBase {

    @Test
    void administradorCadastraVeiculoComFotoEAImagemFicaPublica() throws Exception {
        String resposta = cadastrarVeiculo(tokenAdmin(), fotoPng())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("DISPONIVEL"))
                .andExpect(jsonPath("$.fotoPrincipal", startsWith("/imagens/")))
                .andReturn().getResponse().getContentAsString();

        String foto = JsonPath.read(resposta, "$.fotoPrincipal");
        mvc.perform(get(foto))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
    }

    @Test
    void cadastroSemFotoOuComArquivoQueNaoEImagemERecusado() throws Exception {
        String token = tokenAdmin();
        MockMultipartFile pdf = new MockMultipartFile("foto", "carro.png", "image/png", "%PDF-1.7".getBytes());

        cadastrarVeiculo(token, null).andExpect(status().isBadRequest());
        cadastrarVeiculo(token, pdf).andExpect(status().isBadRequest());
    }

    @Test
    void catalogoPublicoFiltraENaoMostraVeiculoDesativado() throws Exception {
        Integer civic = novoVeiculo();
        novoVeiculo();

        mvc.perform(get("/veiculos").param("busca", "civ").param("precoMax", "130000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/veiculos").param("anoMin", "2023"))
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(delete("/admin/veiculos/" + civic).header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/veiculos")).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/veiculos/" + civic)).andExpect(status().isNotFound());
    }

    @Test
    void dadosSemTipoTambemSaoLidosComoJson() throws Exception {
        String dados = "{\"marca\": \"Fiat\", \"modelo\": \"Pulse\", \"anoFabricacao\": 2023, \"anoModelo\": 2023, "
                + "\"cor\": \"Vermelho\", \"quilometragem\": 0, \"combustivel\": \"FLEX\", "
                + "\"transmissao\": \"MANUAL\", \"preco\": 99000}";

        mvc.perform(multipart("/admin/veiculos")
                        .file(new MockMultipartFile("dados", "", null, dados.getBytes()))
                        .file(fotoPng())
                        .header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modelo").value("Pulse"));
    }
}
