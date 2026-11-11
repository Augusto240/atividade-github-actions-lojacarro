package br.org.edu.ifrn.lojacarro.dto;

import java.math.BigDecimal;

public record FiltroVeiculo(String busca, BigDecimal precoMin, BigDecimal precoMax, Integer anoMin, Integer anoMax) {
}
