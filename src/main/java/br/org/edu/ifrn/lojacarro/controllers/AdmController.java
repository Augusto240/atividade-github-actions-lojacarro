package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.CadastroRequest;
import br.org.edu.ifrn.lojacarro.dto.UsuarioResponse;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.rabbitmq.ConsultaLogs;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import br.org.edu.ifrn.lojacarro.services.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "7. Bonus - ADM e logs")
@RequestMapping("/adm")
public class AdmController {

    private final UsuarioService usuarioService;
    private final RegistroDeOperacoes operacoes;
    private final ConsultaLogs consultaLogs;

    public AdmController(UsuarioService usuarioService, RegistroDeOperacoes operacoes, ConsultaLogs consultaLogs) {
        this.usuarioService = usuarioService;
        this.operacoes = operacoes;
        this.consultaLogs = consultaLogs;
    }

    @GetMapping("/logs")
    public List<String> logs(@RequestParam(defaultValue = "50") int quantidade, @AuthenticationPrincipal Usuario usuario) {
        int limite = Math.max(1, Math.min(quantidade, 500));
        List<String> linhas = consultaLogs.ultimasOperacoes(limite);
        operacoes.registrar(AcaoAuditoria.LOGS_CONSULTADOS, usuario, null, "Consultou as ultimas " + limite + " operacoes");
        return linhas;
    }

    @GetMapping("/administradores")
    public List<UsuarioResponse> listar() {
        return usuarioService.listarAdministradores().stream().map(UsuarioResponse::de).toList();
    }

    @PostMapping("/administradores")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse criar(@Valid @RequestBody CadastroRequest request, @AuthenticationPrincipal Usuario usuario) {
        Usuario administrador = usuarioService.cadastrarAdministrador(request);
        operacoes.registrar(AcaoAuditoria.ADMINISTRADOR_CRIADO, usuario, administrador.getId(),
                "Novo administrador " + administrador.getEmail());
        return UsuarioResponse.de(administrador);
    }

    @DeleteMapping("/administradores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        Usuario administrador = usuarioService.excluirAdministrador(id, usuario);
        operacoes.registrar(AcaoAuditoria.ADMINISTRADOR_EXCLUIDO, usuario, id,
                "Excluiu o administrador " + administrador.getEmail());
    }
}
