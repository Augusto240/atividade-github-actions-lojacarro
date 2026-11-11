package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.FotoVeiculo;

public record FotoResponse(Long id, String url, boolean principal) {

    public static FotoResponse de(FotoVeiculo foto) {
        return new FotoResponse(foto.getId(), "/imagens/" + foto.getArquivo(), foto.isPrincipal());
    }
}
