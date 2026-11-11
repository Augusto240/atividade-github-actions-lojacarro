package br.org.edu.ifrn.lojacarro.repository;

import br.org.edu.ifrn.lojacarro.model.Agendamento;
import br.org.edu.ifrn.lojacarro.model.SituacaoAgendamento;
import br.org.edu.ifrn.lojacarro.model.Usuario;
import br.org.edu.ifrn.lojacarro.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    boolean existsByVeiculoAndSituacaoAndInicioBeforeAndFimAfter(Veiculo veiculo, SituacaoAgendamento situacao,
                                                                 LocalDateTime fim, LocalDateTime inicio);

    List<Agendamento> findByVeiculoIdAndSituacaoAndInicioBetween(Long veiculoId, SituacaoAgendamento situacao,
                                                                LocalDateTime de, LocalDateTime ate);

    List<Agendamento> findByVeiculoAndSituacaoAndInicioAfter(Veiculo veiculo, SituacaoAgendamento situacao,
                                                             LocalDateTime depoisDe);

    List<Agendamento> findByClienteOrderByInicioDesc(Usuario cliente);

    @Query("""
            select a from Agendamento a
            where (:veiculoId is null or a.veiculo.id = :veiculoId)
              and (:situacao is null or a.situacao = :situacao)
              and (:de is null or a.inicio >= :de)
              and (:ate is null or a.inicio < :ate)
            order by a.inicio
            """)
    List<Agendamento> filtrar(@Param("veiculoId") Long veiculoId,
                              @Param("situacao") SituacaoAgendamento situacao,
                              @Param("de") LocalDateTime de,
                              @Param("ate") LocalDateTime ate);
}
