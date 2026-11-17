package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.Combustivel;
import br.org.edu.ifrn.lojacarro.model.Transmissao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record VeiculoRequest(
        @Schema(example = "Honda") @NotBlank @Size(max = 60) String marca,
        @Schema(example = "Civic EXL") @NotBlank @Size(max = 80) String modelo,
        @Schema(example = "2021") @NotNull @Min(1950) @Max(2100) Integer anoFabricacao,
        @Schema(example = "2022") @NotNull @Min(1950) @Max(2100) Integer anoModelo,
        @Schema(example = "Prata") @NotBlank @Size(max = 40) String cor,
        @Schema(example = "30000") @NotNull @PositiveOrZero Integer quilometragem,
        @Schema(example = "FLEX") @NotNull Combustivel combustivel,
        @Schema(example = "AUTOMATICA") @NotNull Transmissao transmissao,
        @Schema(example = "125000") @NotNull @Positive BigDecimal preco,
        @Schema(example = "Unico dono, revisoes na concessionaria") @Size(max = 1000) String descricao) {
}
