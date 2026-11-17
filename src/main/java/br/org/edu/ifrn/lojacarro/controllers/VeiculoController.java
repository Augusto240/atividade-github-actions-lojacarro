package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.FiltroVeiculo;
import br.org.edu.ifrn.lojacarro.dto.HorarioResponse;
import br.org.edu.ifrn.lojacarro.dto.VeiculoResponse;
import br.org.edu.ifrn.lojacarro.model.SituacaoVeiculo;
import br.org.edu.ifrn.lojacarro.services.AgendamentoService;
import br.org.edu.ifrn.lojacarro.services.VeiculoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@Tag(name = "2. Catalogo publico")
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;
    private final AgendamentoService agendamentoService;

    public VeiculoController(VeiculoService veiculoService, AgendamentoService agendamentoService) {
        this.veiculoService = veiculoService;
        this.agendamentoService = agendamentoService;
    }

    @GetMapping
    public List<VeiculoResponse> listar(FiltroVeiculo filtro) {
        return veiculoService.listar(filtro, SituacaoVeiculo.DISPONIVEL);
    }

    @GetMapping("/{id}")
    public VeiculoResponse detalhar(@PathVariable Long id) {
        return veiculoService.detalhar(id, false);
    }

    @GetMapping("/{id}/horarios")
    public List<HorarioResponse> horarios(@PathVariable Long id, @RequestParam LocalDate data) {
        return agendamentoService.horarios(id, data);
    }
}
