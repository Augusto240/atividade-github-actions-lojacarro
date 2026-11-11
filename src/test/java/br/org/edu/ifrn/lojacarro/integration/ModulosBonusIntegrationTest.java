package br.org.edu.ifrn.lojacarro.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ModulosBonusIntegrationTest extends IntegracaoBase {

    @Test
    void vendaMarcaOVeiculoComoVendidoEExcluirDevolveParaOCatalogo() throws Exception {
        Integer veiculo = novoVeiculo();
        String admin = tokenAdmin();

        String resposta = mvc.perform(post("/vendas")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"veiculoId\": " + veiculo + ", \"cliente\": \"Ana Souza\", \"valor\": 120000}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer venda = JsonPath.read(resposta, "$.id");

        mvc.perform(get("/veiculos")).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/vendas/" + venda).header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.cliente").value("Ana Souza"));

        mvc.perform(put("/vendas/" + venda)
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"veiculoId\": " + veiculo + ", \"cliente\": \"Ana Souza\", \"valor\": 118000}"))
                .andExpect(jsonPath("$.valor").value(118000));

        mvc.perform(delete("/vendas/" + venda).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
        mvc.perform(get("/vendas").header("Authorization", "Bearer " + admin)).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/veiculos")).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void naoVendeOMesmoVeiculoDuasVezes() throws Exception {
        Integer veiculo = novoVeiculo();
        String admin = tokenAdmin();
        String venda = "{\"veiculoId\": " + veiculo + ", \"cliente\": \"Ana\", \"valor\": 100000}";

        mvc.perform(post("/vendas").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(venda))
                .andExpect(status().isCreated());
        mvc.perform(post("/vendas").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON).content(venda))
                .andExpect(status().isBadRequest());
    }

    @Test
    void contabilidadeCadastraEditaEExclui() throws Exception {
        String admin = tokenAdmin();

        String resposta = mvc.perform(post("/contabilidade")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": \"Aluguel\", \"tipo\": \"despesa\", \"valor\": 3500}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("DESPESA"))
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(put("/contabilidade/" + id)
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descricao\": \"Aluguel da loja\", \"tipo\": \"DESPESA\", \"valor\": 3600}"))
                .andExpect(jsonPath("$.descricao").value("Aluguel da loja"));
        mvc.perform(get("/contabilidade/" + id).header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(get("/contabilidade").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(delete("/contabilidade/" + id).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
    }

    @Test
    void admCriaEExcluiOutroAdministrador() throws Exception {
        String admin = tokenAdmin();

        String resposta = mvc.perform(post("/adm/administradores")
                        .header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Carla\", \"email\": \"carla@lojacarro.com\", \"senha\": \"senha123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.perfil").value("ADMINISTRADOR"))
                .andReturn().getResponse().getContentAsString();
        Integer carla = JsonPath.read(resposta, "$.id");

        mvc.perform(get("/adm/administradores").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(delete("/adm/administradores/" + carla).header("Authorization", "Bearer " + admin))
                .andExpect(status().isNoContent());
    }

    @Test
    void auditoriaGuardaAsOperacoesEContinuaIntegra() throws Exception {
        String admin = tokenAdmin();

        mvc.perform(get("/auditoria").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk());
        mvc.perform(get("/auditoria/integridade").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.integra").value(true));
    }

    @Test
    void logsDoAdmSemRabbitMqDa503() throws Exception {
        mvc.perform(get("/adm/logs").header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isServiceUnavailable());
    }
}
