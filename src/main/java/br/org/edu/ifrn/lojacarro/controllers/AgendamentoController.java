package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.AgendamentoRequest;
import br.org.edu.ifrn.lojacarro.dto.AgendamentoResponse;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.services.AgendamentoService;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "5. Agendamentos (cliente)")
@RequestMapping("/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;
    private final RegistroDeOperacoes operacoes;

    public AgendamentoController(AgendamentoService agendamentoService, RegistroDeOperacoes operacoes) {
        this.agendamentoService = agendamentoService;
        this.operacoes = operacoes;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse agendar(@Valid @RequestBody AgendamentoRequest request,
                                       @AuthenticationPrincipal Usuario cliente) {
        AgendamentoResponse agendamento = agendamentoService.agendar(cliente, request);
        operacoes.registrar(AcaoAuditoria.AGENDAMENTO_CRIADO, cliente, agendamento.id(),
                "Test drive do " + agendamento.veiculo() + " em " + agendamento.inicio());
        return agendamento;
    }

    @GetMapping("/meus")
    public List<AgendamentoResponse> meus(@AuthenticationPrincipal Usuario cliente) {
        return agendamentoService.meus(cliente);
    }

    @PatchMapping("/{id}/cancelar")
    public AgendamentoResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        AgendamentoResponse agendamento = agendamentoService.cancelar(usuario, id);
        operacoes.registrar(AcaoAuditoria.AGENDAMENTO_CANCELADO, usuario, id,
                "Cancelou o test drive do " + agendamento.veiculo() + " em " + agendamento.inicio());
        return agendamento;
    }
}
