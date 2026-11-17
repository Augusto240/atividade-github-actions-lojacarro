package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.dto.CadastroRequest;
import br.org.edu.ifrn.lojacarro.dto.LoginRequest;
import br.org.edu.ifrn.lojacarro.dto.LoginResponse;
import br.org.edu.ifrn.lojacarro.dto.UsuarioResponse;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.security.JwtTokenProvider;
import br.org.edu.ifrn.lojacarro.services.RegistroDeOperacoes;
import br.org.edu.ifrn.lojacarro.services.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Tag(name = "1. Login e cadastro")
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtTokenProvider tokenProvider;
    private final RegistroDeOperacoes operacoes;

    public AuthController(UsuarioService usuarioService, JwtTokenProvider tokenProvider, RegistroDeOperacoes operacoes) {
        this.usuarioService = usuarioService;
        this.tokenProvider = tokenProvider;
        this.operacoes = operacoes;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse cadastrar(@Valid @RequestBody CadastroRequest request) {
        Usuario usuario = usuarioService.cadastrarCliente(request);
        operacoes.registrar(AcaoAuditoria.USUARIO_CADASTRADO, usuario, usuario.getId(), "Novo cliente " + usuario.getEmail());
        return new LoginResponse(tokenProvider.gerarToken(usuario), UsuarioResponse.de(usuario));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Usuario usuario = usuarioService.autenticar(request).orElse(null);
        if (usuario == null) {
            operacoes.registrar(AcaoAuditoria.LOGIN_FALHA, null, null, "Tentativa de login com " + request.email());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha incorretos");
        }
        operacoes.registrar(AcaoAuditoria.LOGIN_SUCESSO, usuario, usuario.getId(), "Entrou no sistema");
        return new LoginResponse(tokenProvider.gerarToken(usuario), UsuarioResponse.de(usuario));
    }

    @GetMapping("/eu")
    public UsuarioResponse eu(@AuthenticationPrincipal Usuario usuario) {
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Faça login para continuar");
        }
        return UsuarioResponse.de(usuario);
    }
}
