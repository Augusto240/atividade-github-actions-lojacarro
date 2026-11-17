package br.org.edu.ifrn.lojacarro.controllers;

import br.org.edu.ifrn.lojacarro.services.ArmazenamentoFotos;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@Tag(name = "3. Fotos")
public class ImagemController {

    private final ArmazenamentoFotos armazenamento;

    public ImagemController(ArmazenamentoFotos armazenamento) {
        this.armazenamento = armazenamento;
    }

    @GetMapping("/imagens/{arquivo}")
    public ResponseEntity<Resource> mostrar(@PathVariable String arquivo) {
        Resource imagem = armazenamento.carregar(arquivo);
        return ResponseEntity.ok()
                .contentType(tipo(arquivo))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(imagem);
    }

    private MediaType tipo(String arquivo) {
        if (arquivo.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (arquivo.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }
}
