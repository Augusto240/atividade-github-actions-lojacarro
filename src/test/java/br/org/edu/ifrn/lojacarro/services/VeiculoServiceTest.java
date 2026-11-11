package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.VeiculoRequest;
import br.org.edu.ifrn.lojacarro.dto.VeiculoResponse;
import br.org.edu.ifrn.lojacarro.model.*;
import br.org.edu.ifrn.lojacarro.repository.AgendamentoRepository;
import br.org.edu.ifrn.lojacarro.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private ArmazenamentoFotos armazenamento;

    private VeiculoService service;

    @BeforeEach
    void preparar() {
        service = new VeiculoService(veiculoRepository, agendamentoRepository, armazenamento);
    }

    @Test
    void cadastrarSalvaVeiculoComAFotoPrincipal() {
        MockMultipartFile foto = new MockMultipartFile("foto", "civic.png", "image/png", new byte[]{1});
        when(armazenamento.salvar(foto)).thenReturn(new FotoVeiculo("abc.png", "png", 1));
        when(veiculoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        VeiculoResponse resposta = service.cadastrar(civic(2021, 2022), foto);

        assertEquals("Honda", resposta.marca());
        assertEquals(SituacaoVeiculo.DISPONIVEL, resposta.situacao());
        assertEquals("/imagens/abc.png", resposta.fotoPrincipal());
    }

    @Test
    void anoDoModeloAntesDaFabricacaoERecusado() {
        assertThrows(ResponseStatusException.class, () -> service.cadastrar(civic(2022, 2020), null));
        verify(armazenamento, never()).salvar(any());
        verify(veiculoRepository, never()).save(any());
    }

    @Test
    void atualizarTrocaOsDadosDoVeiculo() {
        Veiculo existente = new Veiculo();
        existente.setId(3L);
        when(veiculoRepository.findById(3L)).thenReturn(Optional.of(existente));
        when(veiculoRepository.save(existente)).thenReturn(existente);

        VeiculoResponse resposta = service.atualizar(3L, civic(2021, 2021));

        assertEquals("Civic", resposta.modelo());
        assertEquals(new BigDecimal("120000"), resposta.preco());
    }

    @Test
    void desativarCancelaOsTestDrivesFuturos() {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(3L);
        Agendamento futuro = new Agendamento(new Usuario(), veiculo, LocalDate.now().plusDays(2).atTime(9, 0));
        when(veiculoRepository.findById(3L)).thenReturn(Optional.of(veiculo));
        when(agendamentoRepository.findByVeiculoAndSituacaoAndInicioAfter(eq(veiculo), eq(SituacaoAgendamento.CONFIRMADO), any()))
                .thenReturn(List.of(futuro));

        service.mudarSituacao(3L, SituacaoVeiculo.INATIVO);

        assertEquals(SituacaoVeiculo.INATIVO, veiculo.getSituacao());
        assertEquals(SituacaoAgendamento.CANCELADO, futuro.getSituacao());
    }

    @Test
    void naoDeixaRemoverAUnicaFoto() {
        Veiculo veiculo = new Veiculo();
        FotoVeiculo foto = new FotoVeiculo("abc.png", "png", 1);
        veiculo.adicionarFoto(foto);
        when(veiculoRepository.findById(3L)).thenReturn(Optional.of(veiculo));

        assertThrows(ResponseStatusException.class, () -> service.removerFoto(3L, 1L));
        assertEquals(1, veiculo.getFotos().size());
    }

    private VeiculoRequest civic(int anoFabricacao, int anoModelo) {
        return new VeiculoRequest("Honda", "Civic", anoFabricacao, anoModelo, "Prata", 30000,
                Combustivel.FLEX, Transmissao.AUTOMATICA, new BigDecimal("120000"), "Revisado");
    }
}
