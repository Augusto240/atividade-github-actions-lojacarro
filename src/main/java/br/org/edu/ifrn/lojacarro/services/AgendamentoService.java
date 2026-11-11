package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.AgendamentoRequest;
import br.org.edu.ifrn.lojacarro.dto.AgendamentoResponse;
import br.org.edu.ifrn.lojacarro.dto.HorarioResponse;
import br.org.edu.ifrn.lojacarro.model.*;
import br.org.edu.ifrn.lojacarro.repository.AgendamentoRepository;
import br.org.edu.ifrn.lojacarro.repository.VeiculoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final VeiculoRepository veiculoRepository;
    private final LocalTime abertura;
    private final LocalTime fechamento;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, VeiculoRepository veiculoRepository,
                              @Value("${app.loja.abre:07:00}") String abertura,
                              @Value("${app.loja.fecha:20:00}") String fechamento) {
        this.agendamentoRepository = agendamentoRepository;
        this.veiculoRepository = veiculoRepository;
        this.abertura = LocalTime.parse(abertura);
        this.fechamento = LocalTime.parse(fechamento);
    }

    @Transactional
    public AgendamentoResponse agendar(Usuario cliente, AgendamentoRequest request) {
        LocalDateTime inicio = request.inicio().withSecond(0).withNano(0);

        Veiculo veiculo = veiculoRepository.buscarParaAgendar(request.veiculoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado"));

        if (veiculo.getSituacao() != SituacaoVeiculo.DISPONIVEL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Esse veículo não está disponível para test drive");
        }
        if (inicio.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha uma data e hora no futuro");
        }
        if (foraDoHorario(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A loja faz test drive das " + abertura + " às " + fechamento);
        }

        Agendamento agendamento = new Agendamento(cliente, veiculo, inicio);
        boolean ocupado = agendamentoRepository.existsByVeiculoAndSituacaoAndInicioBeforeAndFimAfter(
                veiculo, SituacaoAgendamento.CONFIRMADO, agendamento.getFim(), agendamento.getInicio());
        if (ocupado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse horário já está reservado para esse veículo");
        }

        return AgendamentoResponse.de(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoResponse cancelar(Usuario usuario, Long id) {
        Agendamento agendamento = buscar(id);

        boolean dono = agendamento.getCliente().getId().equals(usuario.getId());
        if (!dono && !usuario.isAdministrador()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esse agendamento não é seu");
        }
        if (agendamento.getSituacao() != SituacaoAgendamento.CONFIRMADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Só dá para cancelar agendamento confirmado");
        }
        if (!agendamento.getInicio().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Só dá para cancelar agendamento futuro");
        }

        agendamento.setSituacao(SituacaoAgendamento.CANCELADO);
        return AgendamentoResponse.de(agendamentoRepository.save(agendamento));
    }

    @Transactional
    public AgendamentoResponse marcarRealizado(Long id) {
        Agendamento agendamento = buscar(id);
        if (agendamento.getSituacao() != SituacaoAgendamento.CONFIRMADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Só dá para concluir agendamento confirmado");
        }
        agendamento.setSituacao(SituacaoAgendamento.REALIZADO);
        return AgendamentoResponse.de(agendamentoRepository.save(agendamento));
    }

    @Transactional(readOnly = true)
    public List<HorarioResponse> horarios(Long veiculoId, LocalDate data) {
        Veiculo veiculo = veiculoRepository.findById(veiculoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado"));

        List<Agendamento> doDia = agendamentoRepository.findByVeiculoIdAndSituacaoAndInicioBetween(
                veiculoId, SituacaoAgendamento.CONFIRMADO, data.atStartOfDay(), data.plusDays(1).atStartOfDay());

        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime horario = data.atTime(abertura);
        LocalDateTime ultimo = data.atTime(fechamento).minusMinutes(Agendamento.DURACAO_MINUTOS);

        List<HorarioResponse> horarios = new ArrayList<>();
        while (!horario.isAfter(ultimo)) {
            boolean livre = veiculo.getSituacao() == SituacaoVeiculo.DISPONIVEL
                    && horario.isAfter(agora)
                    && !ocupado(horario, doDia);
            horarios.add(new HorarioResponse(horario, livre));
            horario = horario.plusMinutes(Agendamento.DURACAO_MINUTOS);
        }
        return horarios;
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> meus(Usuario cliente) {
        return agendamentoRepository.findByClienteOrderByInicioDesc(cliente)
                .stream()
                .map(AgendamentoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResponse> listar(LocalDate data, Long veiculoId, SituacaoAgendamento situacao) {
        LocalDateTime de = data == null ? null : data.atStartOfDay();
        LocalDateTime ate = data == null ? null : data.plusDays(1).atStartOfDay();
        return agendamentoRepository.filtrar(veiculoId, situacao, de, ate)
                .stream()
                .map(AgendamentoResponse::de)
                .toList();
    }

    private Agendamento buscar(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
    }

    private boolean foraDoHorario(LocalDateTime inicio) {
        LocalTime hora = inicio.toLocalTime();
        LocalTime ultimoInicio = fechamento.minusMinutes(Agendamento.DURACAO_MINUTOS);
        return hora.isBefore(abertura) || hora.isAfter(ultimoInicio);
    }

    private boolean ocupado(LocalDateTime inicio, List<Agendamento> agendamentos) {
        LocalDateTime fim = inicio.plusMinutes(Agendamento.DURACAO_MINUTOS);
        for (Agendamento agendamento : agendamentos) {
            if (agendamento.getInicio().isBefore(fim) && agendamento.getFim().isAfter(inicio)) {
                return true;
            }
        }
        return false;
    }
}
