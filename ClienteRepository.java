package com.freelafin.repository;

import com.freelafin.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByUsuarioIdOrderByRazaoSocialAsc(Long usuarioId);

    Optional<Cliente> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Cliente> findByUsuarioIdAndSegmento(Long usuarioId, String segmento);

    @Query("SELECT c FROM Cliente c WHERE c.usuario.id = :usuarioId " +
           "AND LOWER(c.razaoSocial) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Cliente> buscarPorTermo(@Param("usuarioId") Long usuarioId,
                                  @Param("termo") String termo);

    // Total recebido por cliente (soma NF-e pagas)
    @Query("SELECT COALESCE(SUM(nf.valor), 0) FROM NotaFiscal nf " +
           "WHERE nf.cliente.id = :clienteId AND nf.status = 'EMITIDA' " +
           "AND nf.dataPagamento IS NOT NULL")
    BigDecimal calcularTotalRecebido(@Param("clienteId") Long clienteId);

    // Pendente (NF-e emitidas sem pagamento)
    @Query("SELECT COALESCE(SUM(nf.valor), 0) FROM NotaFiscal nf " +
           "WHERE nf.cliente.id = :clienteId AND nf.status = 'EMITIDA' " +
           "AND nf.dataPagamento IS NULL")
    BigDecimal calcularPendentePagamento(@Param("clienteId") Long clienteId);

    // Faturas atrasadas
    @Query("SELECT COUNT(nf) FROM NotaFiscal nf " +
           "WHERE nf.cliente.id = :clienteId AND nf.status = 'EMITIDA' " +
           "AND nf.dataPagamento IS NULL AND nf.dataVencimento < CURRENT_DATE")
    Long contarFaturasAtrasadas(@Param("clienteId") Long clienteId);
}