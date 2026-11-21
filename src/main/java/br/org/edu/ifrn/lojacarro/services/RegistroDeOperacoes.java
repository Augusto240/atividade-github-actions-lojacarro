package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.dto.LogOperacaoDTO;
import br.org.edu.ifrn.lojacarro.model.AcaoAuditoria;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.rabbitmq.Enviar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RegistroDeOperacoes {

    private static final Logger log = LoggerFactory.getLogger(RegistroDeOperacoes.class);

    private final Enviar enviar;

    public RegistroDeOperacoes(Enviar enviar) {
        this.enviar = enviar;
    }

    public void registrar(AcaoAuditoria acao, Usuario usuario, Long registroId, String descricao) {
        String quem = usuario == null ? "visitante" : usuario.descricao();
        Long usuarioId = usuario == null ? null : usuario.getId();
        String usuarioNome = usuario == null ? null : usuario.getNome();

        log.info("[{}] {} por {}: {}", acao.getModulo(), acao, quem, descricao);
        enviar.enviarMensagem(new LogOperacaoDTO(acao.getModulo(), acao.name(), LocalDateTime.now().withNano(0),
                usuarioId, usuarioNome, registroId, descricao, MDC.get("requestId")));
    }
}
