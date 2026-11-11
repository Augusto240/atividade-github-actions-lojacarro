package br.org.edu.ifrn.lojacarro.services;

import br.org.edu.ifrn.lojacarro.model.FotoVeiculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ArmazenamentoFotosTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
    static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

    @TempDir
    Path pasta;

    private ArmazenamentoFotos armazenamento;

    @BeforeEach
    void preparar() {
        armazenamento = new ArmazenamentoFotos(pasta.toString());
    }

    @Test
    void salvaPngComNomeAleatorioNaPasta() {
        FotoVeiculo foto = armazenamento.salvar(new MockMultipartFile("foto", "carro.png", "image/png", PNG));

        assertEquals("png", foto.getTipo());
        assertTrue(foto.getArquivo().endsWith(".png"));
        assertNotEquals("carro.png", foto.getArquivo());
        assertTrue(Files.exists(pasta.resolve(foto.getArquivo())));
    }

    @Test
    void reconheceJpgEWebpPelosPrimeirosBytes() {
        assertEquals("jpg", armazenamento.descobrirTipo(JPG));
        assertEquals("webp", armazenamento.descobrirTipo(WEBP));
        assertNull(armazenamento.descobrirTipo(PDF));
    }

    @Test
    void recusaPdfMesmoComExtensaoDeImagem() {
        MockMultipartFile disfarcado = new MockMultipartFile("foto", "carro.jpg", "image/jpeg", PDF);

        assertThrows(ResponseStatusException.class, () -> armazenamento.salvar(disfarcado));
    }

    @Test
    void recusaExtensaoQueNaoEDeImagem() {
        MockMultipartFile pdf = new MockMultipartFile("foto", "documento.pdf", "application/pdf", PNG);

        assertThrows(ResponseStatusException.class, () -> armazenamento.salvar(pdf));
    }

    @Test
    void recusaFotoMaiorQueCincoMega() {
        byte[] grande = new byte[(int) ArmazenamentoFotos.TAMANHO_MAXIMO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);

        ResponseStatusException erro = assertThrows(ResponseStatusException.class,
                () -> armazenamento.salvar(new MockMultipartFile("foto", "grande.png", "image/png", grande)));

        assertTrue(erro.getReason().contains("5 MB"));
    }

    @Test
    void recusaSemFoto() {
        assertThrows(ResponseStatusException.class, () -> armazenamento.salvar(null));
    }

    @Test
    void naoDeixaSairDaPastaDeImagens() {
        assertThrows(ResponseStatusException.class, () -> armazenamento.carregar("../application.properties"));
    }
}
