package br.org.edu.ifrn.lojacarro.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AgendamentoIntegrationTest extends IntegracaoBase {

    private final LocalDateTime amanhaAsDez = LocalDate.now().plusDays(1).atTime(10, 0);

    @Test
    void horarioOcupadoDaConflitoAteTrintaMinutosDepois() throws Exception {
        Integer veiculo = novoVeiculo();
        String ana = novoCliente("Ana");
        String bruno = novoCliente("Bruno");

        agendar(ana, veiculo, amanhaAsDez).andExpect(status().isCreated());

        agendar(bruno, veiculo, amanhaAsDez).andExpect(status().isConflict());
        agendar(bruno, veiculo, amanhaAsDez.plusMinutes(15)).andExpect(status().isConflict());
        agendar(bruno, veiculo, amanhaAsDez.plusMinutes(30)).andExpect(status().isCreated());
    }

    @Test
    void cancelarLiberaOHorarioParaOutroCliente() throws Exception {
        Integer veiculo = novoVeiculo();
        String ana = novoCliente("Ana");
        String bruno = novoCliente("Bruno");

        String resposta = agendar(ana, veiculo, amanhaAsDez).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(patch("/agendamentos/" + id + "/cancelar").header("Authorization", "Bearer " + ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("CANCELADO"));

        agendar(bruno, veiculo, amanhaAsDez).andExpect(status().isCreated());
    }

    @Test
    void clienteSoVeECancelaOsProprios() throws Exception {
        Integer veiculo = novoVeiculo();
        String ana = novoCliente("Ana");
        String bruno = novoCliente("Bruno");

        String resposta = agendar(ana, veiculo, amanhaAsDez).andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(get("/agendamentos/meus").header("Authorization", "Bearer " + bruno))
                .andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(get("/agendamentos/meus").header("Authorization", "Bearer " + ana))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(patch("/agendamentos/" + id + "/cancelar").header("Authorization", "Bearer " + bruno))
                .andExpect(status().isForbidden());
    }

    @Test
    void horariosDoDiaMostramOOcupado() throws Exception {
        Integer veiculo = novoVeiculo();
        agendar(novoCliente("Ana"), veiculo, amanhaAsDez).andExpect(status().isCreated());

        mvc.perform(get("/veiculos/" + veiculo + "/horarios").param("data", amanhaAsDez.toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(26)))
                .andExpect(jsonPath("$[6].livre").value(false))
                .andExpect(jsonPath("$[7].livre").value(true));
    }

    @Test
    void administradorFiltraEMarcaComoRealizado() throws Exception {
        Integer veiculo = novoVeiculo();
        String resposta = agendar(novoCliente("Ana"), veiculo, amanhaAsDez)
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");
        String admin = tokenAdmin();

        mvc.perform(get("/admin/agendamentos")
                        .param("data", amanhaAsDez.toLocalDate().toString())
                        .param("veiculoId", veiculo.toString())
                        .header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].cliente").value("Ana"));

        mvc.perform(patch("/admin/agendamentos/" + id + "/realizado").header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.situacao").value("REALIZADO"));
    }

    @Test
    void veiculoVendidoNaoAceitaAgendamento() throws Exception {
        Integer veiculo = novoVeiculo();
        mvc.perform(patch("/admin/veiculos/" + veiculo + "/vendido").header("Authorization", "Bearer " + tokenAdmin()))
                .andExpect(status().isOk());

        agendar(novoCliente("Ana"), veiculo, amanhaAsDez).andExpect(status().isBadRequest());
    }
}
