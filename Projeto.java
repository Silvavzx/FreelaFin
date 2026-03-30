package com.freelafin.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "projetos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Projeto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusProjeto status = StatusProjeto.BRIEFING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorContrato;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal valorPago = BigDecimal.ZERO;

    private LocalDate dataEntrega;

    // Progresso (0-100)
    @Builder.Default
    private Integer progresso = 0;

    // Tipo de pagamento
    @Column(nullable = false)
    @Builder.Default
    private String tipoPagamento = "A_VISTA"; // A_VISTA ou PARCELADO

    private Integer totalParcelas;
    private Integer parcelasPagas;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<NotaFiscal> notasFiscais;

    @OneToMany(mappedBy = "projeto", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Tarefa> tarefas;

    // ── Calculated fields ──
    @Transient
    public BigDecimal getValorRestante() {
        if (valorContrato == null || valorPago == null) return BigDecimal.ZERO;
        return valorContrato.subtract(valorPago);
    }

    @Transient
    public int getPercentualPago() {
        if (valorContrato == null || valorContrato.compareTo(BigDecimal.ZERO) == 0) return 0;
        return valorPago.multiply(BigDecimal.valueOf(100))
                        .divide(valorContrato, 0, java.math.RoundingMode.DOWN)
                        .intValue();
    }

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        atualizadoEm = LocalDateTime.now();
    }
}