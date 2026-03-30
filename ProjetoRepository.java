package com.freelafin.repository;

import com.freelafin.model.Projeto;
import com.freelafin.model.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjetoRepository extends JpaRepository<Projeto, Long> {

    List<Projeto> findByUsuarioIdOrderByDataEntregaAsc(Long usuarioId);

    List<Projeto> findByUsuarioIdAndStatus(Long usuarioId, StatusProjeto status);

    Optional<Projeto> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Projeto> findByClienteIdAndUsuarioId(Long clienteId, Long usuarioId);

    // Projetos ativos (não cancelados/concluídos)
    @Query("SELECT p FROM Projeto p WHERE p.usuario.id = :usuarioId " +
           "AND p.status NOT IN ('CONCLUIDO', 'CANCELADO') ORDER BY p.dataEntrega ASC")
    List<Projeto> findAtivos(@Param("usuarioId") Long usuarioId);

    // Concluídos no mês
    @Query("SELECT COUNT(p) FROM Projeto p WHERE p.usuario.id = :usuarioId " +
           "AND p.status = 'CONCLUIDO' " +
           "AND YEAR(p.atualizadoEm) = :ano AND MONTH(p.atualizadoEm) = :mes")
    Long contarConcluidosNoMes(@Param("usuarioId") Long usuarioId,
                                @Param("ano") int ano,
                                @Param("mes") int mes);

    // Total a receber (restante de projetos ativos)
    @Query("SELECT COALESCE(SUM(p.valorContrato - p.valorPago), 0) FROM Projeto p " +
           "WHERE p.usuario.id = :usuarioId AND p.status NOT IN ('CONCLUIDO','CANCELADO')")
    BigDecimal calcularTotalAReceber(@Param("usuarioId") Long usuarioId);

    // Projetos com entrega próxima
    @Query("SELECT p FROM Projeto p WHERE p.usuario.id = :usuarioId " +
           "AND p.status NOT IN ('CONCLUIDO','CANCELADO') " +
           "AND p.dataEntrega BETWEEN :hoje AND :limite ORDER BY p.dataEntrega ASC")
    List<Projeto> findComEntregaProxima(@Param("usuarioId") Long usuarioId,
                                         @Param("hoje") LocalDate hoje,
                                         @Param("limite") LocalDate limite);
}