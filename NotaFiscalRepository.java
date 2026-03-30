package com.freelafin.repository;

import com.freelafin.model.NotaFiscal;
import com.freelafin.model.StatusNfe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {

    List<NotaFiscal> findByUsuarioIdOrderByDataEmissaoDesc(Long usuarioId);

    List<NotaFiscal> findByClienteIdOrderByDataEmissaoDesc(Long clienteId);

    Optional<NotaFiscal> findByIdAndUsuarioId(Long id, Long usuarioId);

    Optional<NotaFiscal> findByNumero(String numero);

    List<NotaFiscal> findByUsuarioIdAndStatus(Long usuarioId, StatusNfe status);

    // Faturamento do mês
    @Query("SELECT COALESCE(SUM(nf.valor), 0) FROM NotaFiscal nf " +
           "WHERE nf.usuario.id = :usuarioId AND nf.status = 'EMITIDA' " +
           "AND YEAR(nf.dataEmissao) = :ano AND MONTH(nf.dataEmissao) = :mes")
    BigDecimal calcularFaturamentoMes(@Param("usuarioId") Long usuarioId,
                                       @Param("ano") int ano,
                                       @Param("mes") int mes);

    // Faturamento anual
    @Query("SELECT COALESCE(SUM(nf.valor), 0) FROM NotaFiscal nf " +
           "WHERE nf.usuario.id = :usuarioId AND nf.status = 'EMITIDA' " +
           "AND YEAR(nf.dataEmissao) = :ano")
    BigDecimal calcularFaturamentoAnual(@Param("usuarioId") Long usuarioId,
                                         @Param("ano") int ano);

    // Gerar próximo número NF-e
    @Query("SELECT COUNT(nf) FROM NotaFiscal nf WHERE nf.usuario.id = :usuarioId " +
           "AND YEAR(nf.criadoEm) = :ano")
    Long contarNfeNoAno(@Param("usuarioId") Long usuarioId, @Param("ano") int ano);
}