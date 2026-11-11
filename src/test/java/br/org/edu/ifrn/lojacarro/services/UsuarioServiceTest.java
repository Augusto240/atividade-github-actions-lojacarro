package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.CadastroRequest;
import br.org.edu.ifrn.lojacarro.dto.LoginRequest;
import br.org.edu.ifrn.lojacarro.model.Perfil;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(usuarioRepository, encoder);
    }

    @Test
    void cadastroPublicoSempreCriaClienteComSenhaCriptografada() {
        when(usuarioRepository.save(any())).thenAnswer(chamada -> chamada.getArgument(0));

        Usuario usuario = service.cadastrarCliente(new CadastroRequest("Ana", " Ana@Email.com ", "senha123", null));

        assertEquals(Perfil.CLIENTE, usuario.getPerfil());
        assertEquals("ana@email.com", usuario.getEmail());
        assertNotEquals("senha123", usuario.getSenha());
        assertTrue(encoder.matches("senha123", usuario.getSenha()));
    }

    @Test
    void emailRepetidoERecusado() {
        when(usuarioRepository.existsByEmail("ana@email.com")).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> service.cadastrarCliente(new CadastroRequest("Ana", "ana@email.com", "senha123", null)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void loginComSenhaCertaEErrada() {
        Usuario ana = new Usuario();
        ana.setEmail("ana@email.com");
        ana.setSenha(encoder.encode("senha123"));
        when(usuarioRepository.findByEmail("ana@email.com")).thenReturn(Optional.of(ana));

        assertTrue(service.autenticar(new LoginRequest("ana@email.com", "senha123")).isPresent());
        assertTrue(service.autenticar(new LoginRequest("ana@email.com", "errada")).isEmpty());
    }

    @Test
    void administradorNaoExcluiASiMesmo() {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setPerfil(Perfil.ADMINISTRADOR);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));

        assertThrows(ResponseStatusException.class, () -> service.excluirAdministrador(1L, admin));
        verify(usuarioRepository, never()).delete(any());
    }
}
