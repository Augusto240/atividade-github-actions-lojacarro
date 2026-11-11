package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.model.FotoVeiculo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ArmazenamentoFotos {

    public static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;

    private static final Logger log = LoggerFactory.getLogger(ArmazenamentoFotos.class);
    private static final List<String> EXTENSOES = List.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Pattern NOME_VALIDO = Pattern.compile("[a-f0-9-]{36}\\.(jpg|png|webp)");

    private final Path pasta;

    public ArmazenamentoFotos(@Value("${app.pasta-imagens:IMG}") String pasta) {
        this.pasta = Path.of(pasta).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.pasta);
        } catch (IOException e) {
            throw new UncheckedIOException("Nao consegui criar a pasta de imagens " + this.pasta, e);
        }
    }

    public FotoVeiculo salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Envie uma foto do veículo");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A foto pode ter no máximo 5 MB");
        }
        if (!extensaoAceita(arquivo.getOriginalFilename())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato não aceito. Use JPG, JPEG, PNG ou WebP");
        }

        try {
            byte[] bytes = arquivo.getBytes();
            String tipo = descobrirTipo(bytes);
            if (tipo == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O arquivo não é uma imagem JPG, PNG ou WebP de verdade");
            }

            String nome = UUID.randomUUID() + "." + tipo;
            Files.write(pasta.resolve(nome), bytes);
            log.info("Foto salva em {} ({} bytes)", nome, bytes.length);
            return new FotoVeiculo(nome, tipo, bytes.length);
        } catch (IOException e) {
            throw new UncheckedIOException("Nao consegui salvar a foto", e);
        }
    }

    public Resource carregar(String arquivo) {
        if (!NOME_VALIDO.matcher(arquivo).matches() || !Files.exists(pasta.resolve(arquivo))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagem não encontrada");
        }
        return new PathResource(pasta.resolve(arquivo));
    }

    public void apagar(String arquivo) {
        try {
            Files.deleteIfExists(pasta.resolve(arquivo));
        } catch (IOException e) {
            log.warn("Nao consegui apagar a foto {}", arquivo);
        }
    }

    String descobrirTipo(byte[] b) {
        if (b.length >= 3 && b[0] == (byte) 0xFF && b[1] == (byte) 0xD8 && b[2] == (byte) 0xFF) {
            return "jpg";
        }
        if (b.length >= 4 && b[0] == (byte) 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return "png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }

    private boolean extensaoAceita(String nomeOriginal) {
        if (nomeOriginal == null) {
            return false;
        }
        String nome = nomeOriginal.toLowerCase(Locale.ROOT);
        return EXTENSOES.stream().anyMatch(nome::endsWith);
    }
}
