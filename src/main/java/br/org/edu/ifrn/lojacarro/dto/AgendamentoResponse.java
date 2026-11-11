package br.org.edu.ifrn.lojacarro.dto;

import br.org.edu.ifrn.lojacarro.model.Agendamento;
import br.org.edu.ifrn.lojacarro.model.FotoVeiculo;
import br.org.edu.ifrn.lojacarro.model.SituacaoAgendamento;

import java.time.LocalDateTime;
import java.util.List;

public record AgendamentoResponse(Long id, Long veiculoId, String veiculo, String fotoVeiculo, Long clienteId,
                                  String cliente, String emailCliente, String telefoneCliente,
                                  LocalDateTime inicio, LocalDateTime fim, SituacaoAgendamento situacao) {

    public static AgendamentoResponse de(Agendamento agendamento) {
        List<FotoVeiculo> fotos = agendamento.getVeiculo().getFotos();
        String foto = fotos.isEmpty() ? null : "/imagens/" + fotos.get(0).getArquivo();
        return new AgendamentoResponse(agendamento.getId(), agendamento.getVeiculo().getId(),
                agendamento.getVeiculo().nomeCompleto(), foto, agendamento.getCliente().getId(),
                agendamento.getCliente().getNome(), agendamento.getCliente().getEmail(),
                agendamento.getCliente().getTelefone(), agendamento.getInicio(), agendamento.getFim(),
                agendamento.getSituacao());
    }
}
