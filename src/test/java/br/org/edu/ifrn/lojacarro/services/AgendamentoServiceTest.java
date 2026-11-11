package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.AgendamentoRequest;
import br.org.edu.ifrn.lojacarro.dto.AgendamentoResponse;
import br.org.edu.ifrn.lojacarro.dto.HorarioResponse;
import br.org.edu.ifrn.lojacarro.model.*;
import br.org.edu.ifrn.lojacarro.repository.AgendamentoRepository;
import br.org.edu.ifrn.lojacarro.repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private VeiculoRepository veiculoRepository;

    private AgendamentoService service;
    private Usuario cliente;
    private Veiculo veiculo;
    private LocalDateTime amanhaAsDez;

    @BeforeEach
    void preparar() {
        service = new AgendamentoService(agendamentoRepository, veiculoRepository, "07:00", "20:00");
        cliente = usuario(1L, Perfil.CLIENTE);
        veiculo = new Veiculo();
        veiculo.setId(10L);
        veiculo.setMarca("Honda");
        veiculo.setModelo("Civic");
        veiculo.setAnoModelo(2022);
        amanhaAsDez = LocalDate.now().plusDays(1).atTime(10, 0);
    }

    @Test
    void agendarEmHorarioLivreSalvaComTrintaMinutos() {
        when(veiculoRepository.buscarParaAgendar(10L)).thenReturn(Optional.of(veiculo));
        when(agendamentoRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        AgendamentoResponse resposta = service.agendar(cliente, new AgendamentoRequest(10L, amanhaAsDez));

        assertEquals(amanhaAsDez, resposta.inicio());
        assertEquals(amanhaAsDez.plusMinutes(30), resposta.fim());
        assertEquals(SituacaoAgendamento.CONFIRMADO, resposta.situacao());
    }

    @Test
    void agendarEmHorarioOcupadoDaConflito() {
        when(veiculoRepository.buscarParaAgendar(10L)).thenReturn(Optional.of(veiculo));
        when(agendamentoRepository.existsByVeiculoAndSituacaoAndInicioBeforeAndFimAfter(
                veiculo, SituacaoAgendamento.CONFIRMADO, amanhaAsDez.plusMinutes(30), amanhaAsDez)).thenReturn(true);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.agendar(cliente, new AgendamentoRequest(10L, amanhaAsDez)));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void agendarNoPassadoERecusado() {
        when(veiculoRepository.buscarParaAgendar(10L)).thenReturn(Optional.of(veiculo));
        LocalDateTime ontem = LocalDate.now().minusDays(1).atTime(10, 0);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.agendar(cliente, new AgendamentoRequest(10L, ontem)));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void agendarForaDoHorarioDaLojaERecusado() {
        when(veiculoRepository.buscarParaAgendar(10L)).thenReturn(Optional.of(veiculo));
        LocalDateTime cedoDemais = amanhaAsDez.withHour(6).withMinute(30);
        LocalDateTime tardeDemais = amanhaAsDez.withHour(19).withMinute(45);

        assertThrows(ResponseStatusException.class,
                () -> service.agendar(cliente, new AgendamentoRequest(10L, cedoDemais)));
        assertThrows(ResponseStatusException.class,
                () -> service.agendar(cliente, new AgendamentoRequest(10L, tardeDemais)));
    }

    @Test
    void agendarVeiculoVendidoERecusado() {
        veiculo.setSituacao(SituacaoVeiculo.VENDIDO);
        when(veiculoRepository.buscarParaAgendar(10L)).thenReturn(Optional.of(veiculo));

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.agendar(cliente, new AgendamentoRequest(10L, amanhaAsDez)));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
    }

    @Test
    void cancelarAgendamentoFuturoMudaParaCancelado() {
        Agendamento agendamento = new Agendamento(cliente, veiculo, amanhaAsDez);
        when(agendamentoRepository.findById(5L)).thenReturn(Optional.of(agendamento));
        when(agendamentoRepository.save(agendamento)).thenReturn(agendamento);

        AgendamentoResponse resposta = service.cancelar(cliente, 5L);

        assertEquals(SituacaoAgendamento.CANCELADO, resposta.situacao());
    }

    @Test
    void cancelarAgendamentoQueJaPassouERecusado() {
        Agendamento agendamento = new Agendamento(cliente, veiculo, LocalDateTime.now().minusHours(2));
        when(agendamentoRepository.findById(5L)).thenReturn(Optional.of(agendamento));

        assertThrows(ResponseStatusException.class, () -> service.cancelar(cliente, 5L));
        assertEquals(SituacaoAgendamento.CONFIRMADO, agendamento.getSituacao());
    }

    @Test
    void clienteNaoCancelaAgendamentoDeOutroCliente() {
        Agendamento agendamento = new Agendamento(cliente, veiculo, amanhaAsDez);
        when(agendamentoRepository.findById(5L)).thenReturn(Optional.of(agendamento));
        Usuario outroCliente = usuario(2L, Perfil.CLIENTE);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> service.cancelar(outroCliente, 5L));

        assertEquals(HttpStatus.FORBIDDEN, erro.getStatusCode());
    }

    @Test
    void horariosMarcamComoOcupadoQuemBateComAgendamento() {
        when(veiculoRepository.findById(10L)).thenReturn(Optional.of(veiculo));
        Agendamento existente = new Agendamento(cliente, veiculo, amanhaAsDez.withMinute(15));
        when(agendamentoRepository.findByVeiculoIdAndSituacaoAndInicioBetween(any(), any(), any(), any()))
                .thenReturn(List.of(existente));

        List<HorarioResponse> horarios = service.horarios(10L, amanhaAsDez.toLocalDate());

        assertEquals(26, horarios.size());
        assertFalse(livre(horarios, 10, 0));
        assertFalse(livre(horarios, 10, 30));
        assertTrue(livre(horarios, 11, 0));
    }

    private boolean livre(List<HorarioResponse> horarios, int hora, int minuto) {
        return horarios.stream()
                .filter(h -> h.inicio().getHour() == hora && h.inicio().getMinute() == minuto)
                .findFirst()
                .orElseThrow()
                .livre();
    }

    private Usuario usuario(Long id, Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Cliente " + id);
        usuario.setEmail("cliente" + id + "@email.com");
        usuario.setPerfil(perfil);
        return usuario;
    }
}
