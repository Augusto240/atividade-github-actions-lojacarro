package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.FiltroVeiculo;
import br.org.edu.ifrn.lojacarro.dto.VeiculoRequest;
import br.org.edu.ifrn.lojacarro.dto.VeiculoResponse;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.SituacaoVeiculo;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import br.org.edu.ifrn.lojacarro.services.VeiculoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@Tag(name = "4. Veiculos (admin)")
@RequestMapping("/admin/veiculos")
public class AdminVeiculoController {

    private final VeiculoService veiculoService;
    private final RegistroDeOperacoes operacoes;

    public AdminVeiculoController(VeiculoService veiculoService, RegistroDeOperacoes operacoes) {
        this.veiculoService = veiculoService;
        this.operacoes = operacoes;
    }

    @GetMapping
    public List<VeiculoResponse> listar(FiltroVeiculo filtro, @RequestParam(required = false) SituacaoVeiculo situacao) {
        return veiculoService.listar(filtro, situacao);
    }

    @GetMapping("/{id}")
    public VeiculoResponse detalhar(@PathVariable Long id) {
        return veiculoService.detalhar(id, true);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoResponse cadastrar(@Valid @RequestPart("dados") VeiculoRequest dados,
                                     @RequestPart(value = "foto", required = false) MultipartFile foto,
                                     @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.cadastrar(dados, foto);
        operacoes.registrar(AcaoAuditoria.VEICULO_CRIADO, usuario, veiculo.id(), "Cadastrou o " + veiculo.nome());
        return veiculo;
    }

    @PutMapping("/{id}")
    public VeiculoResponse atualizar(@PathVariable Long id, @Valid @RequestBody VeiculoRequest dados,
                                     @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.atualizar(id, dados);
        operacoes.registrar(AcaoAuditoria.VEICULO_ATUALIZADO, usuario, id, "Editou o " + veiculo.nome());
        return veiculo;
    }

    @PostMapping(value = "/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public VeiculoResponse adicionarFoto(@PathVariable Long id,
                                         @RequestPart(value = "foto", required = false) MultipartFile foto,
                                         @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.adicionarFoto(id, foto);
        operacoes.registrar(AcaoAuditoria.FOTO_ADICIONADA, usuario, id, "Nova foto no " + veiculo.nome());
        return veiculo;
    }

    @DeleteMapping("/{id}/fotos/{fotoId}")
    public VeiculoResponse removerFoto(@PathVariable Long id, @PathVariable Long fotoId,
                                       @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.removerFoto(id, fotoId);
        operacoes.registrar(AcaoAuditoria.FOTO_REMOVIDA, usuario, id, "Removeu uma foto do " + veiculo.nome());
        return veiculo;
    }

    @PatchMapping("/{id}/vendido")
    public VeiculoResponse marcarVendido(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.mudarSituacao(id, SituacaoVeiculo.VENDIDO);
        operacoes.registrar(AcaoAuditoria.VEICULO_VENDIDO, usuario, id, "Marcou como vendido o " + veiculo.nome());
        return veiculo;
    }

    @PatchMapping("/{id}/reativar")
    public VeiculoResponse reativar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.mudarSituacao(id, SituacaoVeiculo.DISPONIVEL);
        operacoes.registrar(AcaoAuditoria.VEICULO_REATIVADO, usuario, id, "Colocou de volta a venda o " + veiculo.nome());
        return veiculo;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        VeiculoResponse veiculo = veiculoService.mudarSituacao(id, SituacaoVeiculo.INATIVO);
        operacoes.registrar(AcaoAuditoria.VEICULO_DESATIVADO, usuario, id, "Desativou o " + veiculo.nome());
    }
}
