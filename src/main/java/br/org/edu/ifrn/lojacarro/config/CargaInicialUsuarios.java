package br.org.edu.ifrn.lojacarro.config;

import br.org.edu.ifrn.lojacarro.dto.CadastroRequest;
import br.org.edu.ifrn.lojacarro.model.Perfil;
import br.org.edu.ifrn.lojacarro.repository.UsuarioRepository;
import br.org.edu.ifrn.lojacarro.services.UsuarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class CargaInicialUsuarios implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicialUsuarios.class);

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final String email;
    private final String senha;

    public CargaInicialUsuarios(UsuarioRepository usuarioRepository, UsuarioService usuarioService,
                                @Value("${app.admin.email}") String email,
                                @Value("${app.admin.senha:}") String senha) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByPerfil(Perfil.ADMINISTRADOR)) {
            return;
        }
        if (senha.isBlank()) {
            log.warn("Nenhum administrador cadastrado. Defina ADMIN_SENHA_INICIAL para criar o primeiro");
            return;
        }
        usuarioService.cadastrarAdministrador(new CadastroRequest("Administrador", email, senha, null));
        log.info("Administrador inicial criado com o e-mail {}", email);
    }
}
