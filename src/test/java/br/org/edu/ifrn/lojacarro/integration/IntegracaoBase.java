package br.org.edu.ifrn.lojacarro.integration;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = "classpath:seed.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
abstract class IntegracaoBase {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

    @Autowired
    MockMvc mvc;

    String tokenAdmin() throws Exception {
        return login("admin@lojacarro.com", "admin123");
    }

    String login(String email, String senha) throws Exception {
        String resposta = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"" + email + "\", \"senha\": \"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    String novoCliente(String nome) throws Exception {
        String email = nome.toLowerCase() + "@email.com";
        String resposta = mvc.perform(post("/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"" + nome + "\", \"email\": \"" + email + "\", \"senha\": \"senha123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    ResultActions cadastrarVeiculo(String token, MockMultipartFile foto) throws Exception {
        var requisicao = multipart("/admin/veiculos");
        if (foto != null) {
            requisicao.file(foto);
        }
        requisicao.param("marca", "Honda")
                .param("modelo", "Civic")
                .param("anoFabricacao", "2021")
                .param("anoModelo", "2022")
                .param("cor", "Prata")
                .param("quilometragem", "30000")
                .param("combustivel", "FLEX")
                .param("transmissao", "AUTOMATICA")
                .param("preco", "125000")
                .header("Authorization", "Bearer " + token);
        return mvc.perform(requisicao);
    }

    Integer novoVeiculo() throws Exception {
        String resposta = cadastrarVeiculo(tokenAdmin(), fotoPng())
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    ResultActions agendar(String token, Integer veiculoId, LocalDateTime inicio) throws Exception {
        return mvc.perform(post("/agendamentos")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"veiculoId\": " + veiculoId + ", \"inicio\": \"" + inicio + "\"}"));
    }

    MockMultipartFile fotoPng() {
        return new MockMultipartFile("foto", "civic.png", "image/png", PNG);
    }
}
