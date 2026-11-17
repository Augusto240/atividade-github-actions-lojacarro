package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.AgendamentoResponse;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.SituacaoAgendamento;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.services.AgendamentoService;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "6. Agendamentos (admin)")
@RequestMapping("/admin/agendamentos")
public class AdminAgendamentoController {

    private final AgendamentoService agendamentoService;
    private final RegistroDeOperacoes operacoes;

    public AdminAgendamentoController(AgendamentoService agendamentoService, RegistroDeOperacoes operacoes) {
        this.agendamentoService = agendamentoService;
        this.operacoes = operacoes;
    }

    @GetMapping
    public List<AgendamentoResponse> listar(@RequestParam(required = false) LocalDate data,
                                            @RequestParam(required = false) Long veiculoId,
                                            @RequestParam(required = false) SituacaoAgendamento situacao) {
        return agendamentoService.listar(data, veiculoId, situacao);
    }

    @PatchMapping("/{id}/realizado")
    public AgendamentoResponse marcarRealizado(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        AgendamentoResponse agendamento = agendamentoService.marcarRealizado(id);
        operacoes.registrar(AcaoAuditoria.AGENDAMENTO_REALIZADO, usuario, id,
                "Test drive do " + agendamento.veiculo() + " com " + agendamento.cliente() + " foi realizado");
        return agendamento;
    }
}
