package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.CadastroRequest;
import br.org.edu.ifrn.lojacarro.dto.LoginRequest;
import br.org.edu.ifrn.lojacarro.model.Perfil;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrarCliente(CadastroRequest request) {
        return cadastrar(request, Perfil.CLIENTE);
    }

    public Usuario cadastrarAdministrador(CadastroRequest request) {
        return cadastrar(request, Perfil.ADMINISTRADOR);
    }

    public Optional<Usuario> autenticar(LoginRequest request) {
        return usuarioRepository.findByEmail(normalizarEmail(request.email()))
                .filter(usuario -> passwordEncoder.matches(request.senha(), usuario.getSenha()));
    }

    public List<Usuario> listarAdministradores() {
        return usuarioRepository.findByPerfilOrderByNome(Perfil.ADMINISTRADOR);
    }

    public Usuario excluirAdministrador(Long id, Usuario quemPediu) {
        Usuario administrador = usuarioRepository.findById(id)
                .filter(Usuario::isAdministrador)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Administrador não encontrado"));

        if (administrador.getId().equals(quemPediu.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Você não pode excluir a sua própria conta");
        }
        if (usuarioRepository.countByPerfil(Perfil.ADMINISTRADOR) <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A loja precisa ter pelo menos um administrador");
        }

        usuarioRepository.delete(administrador);
        return administrador;
    }

    private Usuario cadastrar(CadastroRequest request, Perfil perfil) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com esse e-mail");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(request.senha()));
        usuario.setTelefone(request.telefone());
        usuario.setPerfil(perfil);
        return usuarioRepository.save(usuario);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
