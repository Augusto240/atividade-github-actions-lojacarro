package br.org.edu.ifrn.lojacarro.dto;

import java.time.LocalDateTime;

public record HorarioResponse(LocalDateTime inicio, boolean livre) {
}
