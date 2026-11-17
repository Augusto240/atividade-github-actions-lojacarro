package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.LancamentoRequest;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Lancamento;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.services.ContabilidadeService;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "7. Bonus - Contabilidade")
@RequestMapping("/contabilidade")
public class ContabilidadeController {

    private final ContabilidadeService service;
    private final RegistroDeOperacoes operacoes;

    public ContabilidadeController(ContabilidadeService service, RegistroDeOperacoes operacoes) {
        this.service = service;
        this.operacoes = operacoes;
    }

    @GetMapping
    public List<Lancamento> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Lancamento buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Lancamento criar(@RequestBody LancamentoRequest request, @AuthenticationPrincipal Usuario usuario) {
        Lancamento lancamento = service.criar(request);
        operacoes.registrar(AcaoAuditoria.LANCAMENTO_CRIADO, usuario, lancamento.getId(), lancamento.toString());
        return lancamento;
    }

    @PutMapping("/{id}")
    public Lancamento atualizar(@PathVariable Long id, @RequestBody LancamentoRequest request,
                                @AuthenticationPrincipal Usuario usuario) {
        Lancamento lancamento = service.atualizar(id, request);
        operacoes.registrar(AcaoAuditoria.LANCAMENTO_ATUALIZADO, usuario, lancamento.getId(), lancamento.toString());
        return lancamento;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        Lancamento lancamento = service.excluir(id);
        operacoes.registrar(AcaoAuditoria.LANCAMENTO_EXCLUIDO, usuario, id, lancamento.toString());
    }
}
