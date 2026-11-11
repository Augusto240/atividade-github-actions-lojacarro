package br.org.edu.ifrn.lojacarro.repository;

import br.org.edu.ifrn.lojacarro.model.SituacaoVeiculo;
import br.org.edu.ifrn.lojacarro.model.Veiculo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {

    @Query("""
            select v from Veiculo v
            where (:situacao is null or v.situacao = :situacao)
              and (:busca is null or lower(v.marca) like :busca or lower(v.modelo) like :busca)
              and (:precoMin is null or v.preco >= :precoMin)
              and (:precoMax is null or v.preco <= :precoMax)
              and (:anoMin is null or v.anoModelo >= :anoMin)
              and (:anoMax is null or v.anoModelo <= :anoMax)
            order by v.id desc
            """)
    List<Veiculo> filtrar(@Param("situacao") SituacaoVeiculo situacao,
                          @Param("busca") String busca,
                          @Param("precoMin") BigDecimal precoMin,
                          @Param("precoMax") BigDecimal precoMax,
                          @Param("anoMin") Integer anoMin,
                          @Param("anoMax") Integer anoMax);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veiculo v where v.id = :id")
    Optional<Veiculo> buscarParaAgendar(@Param("id") Long id);
}
