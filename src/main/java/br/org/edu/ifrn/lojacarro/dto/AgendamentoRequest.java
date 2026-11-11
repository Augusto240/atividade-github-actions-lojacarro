package br.org.edu.ifrn.lojacarro.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AgendamentoRequest(@NotNull Long veiculoId, @NotNull LocalDateTime inicio) {
}
