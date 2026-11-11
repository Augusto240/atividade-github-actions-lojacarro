package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.Combustivel;
import br.org.edu.ifrn.lojacarro.model.SituacaoVeiculo;
import br.org.edu.ifrn.lojacarro.model.Transmissao;
import br.org.edu.ifrn.lojacarro.model.Veiculo;

import java.math.BigDecimal;
import java.util.List;

public record VeiculoResponse(Long id, String marca, String modelo, int anoFabricacao, int anoModelo, String cor,
                              int quilometragem, Combustivel combustivel, Transmissao transmissao, BigDecimal preco,
                              String descricao, SituacaoVeiculo situacao, String fotoPrincipal,
                              List<FotoResponse> fotos) {

    public static VeiculoResponse de(Veiculo veiculo) {
        List<FotoResponse> fotos = veiculo.getFotos().stream().map(FotoResponse::de).toList();
        String fotoPrincipal = fotos.isEmpty() ? null : fotos.get(0).url();
        return new VeiculoResponse(veiculo.getId(), veiculo.getMarca(), veiculo.getModelo(),
                veiculo.getAnoFabricacao(), veiculo.getAnoModelo(), veiculo.getCor(), veiculo.getQuilometragem(),
                veiculo.getCombustivel(), veiculo.getTransmissao(), veiculo.getPreco(), veiculo.getDescricao(),
                veiculo.getSituacao(), fotoPrincipal, fotos);
    }

    public String nome() {
        return marca + " " + modelo + " " + anoModelo;
    }
}
