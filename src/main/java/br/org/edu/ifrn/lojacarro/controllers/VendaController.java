package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.VendaRequest;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.model.Venda;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import br.org.edu.ifrn.lojacarro.services.VendaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "7. Bonus - Vendas")
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService service;
    private final RegistroDeOperacoes operacoes;

    public VendaController(VendaService service, RegistroDeOperacoes operacoes) {
        this.service = service;
        this.operacoes = operacoes;
    }

    @GetMapping
    public List<Venda> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Venda buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Venda criar(@RequestBody VendaRequest request, @AuthenticationPrincipal Usuario usuario) {
        Venda venda = service.criar(request);
        operacoes.registrar(AcaoAuditoria.VENDA_CRIADA, usuario, venda.getId(), venda.toString());
        return venda;
    }

    @PutMapping("/{id}")
    public Venda atualizar(@PathVariable Long id, @RequestBody VendaRequest request,
                           @AuthenticationPrincipal Usuario usuario) {
        Venda venda = service.atualizar(id, request);
        operacoes.registrar(AcaoAuditoria.VENDA_ATUALIZADA, usuario, venda.getId(), venda.toString());
        return venda;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        Venda venda = service.excluir(id);
        operacoes.registrar(AcaoAuditoria.VENDA_EXCLUIDA, usuario, id, venda.toString());
    }
}
