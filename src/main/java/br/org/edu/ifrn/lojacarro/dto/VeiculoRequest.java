package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.Combustivel;
import br.org.edu.ifrn.lojacarro.model.Transmissao;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VeiculoRequest(
        @NotBlank @Size(max = 60) String marca,
        @NotBlank @Size(max = 80) String modelo,
        @NotNull @Min(1950) @Max(2100) Integer anoFabricacao,
        @NotNull @Min(1950) @Max(2100) Integer anoModelo,
        @NotBlank @Size(max = 40) String cor,
        @NotNull @PositiveOrZero Integer quilometragem,
        @NotNull Combustivel combustivel,
        @NotNull Transmissao transmissao,
        @NotNull @Positive BigDecimal preco,
        @Size(max = 1000) String descricao) {
}
