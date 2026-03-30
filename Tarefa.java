package com.freelafin.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tarefas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id")
    private Projeto projeto;

    @Column(nullable = false)
    private String titulo;

    private String descricao;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CategoriaTarefa categoria = CategoriaTarefa.OUTRO;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PrioridadeTarefa prioridade = PrioridadeTarefa.MEDIA;

    @Builder.Default
    private Boolean concluida = false;

    private LocalDate dataVencimento;
    private LocalDateTime concluidaEm;

    // Para tarefas do tipo PAGAMENTO
    private String numeroFatura;
    private BigDecimal valorFatura;

    // Para tarefas fiscais
    private BigDecimal multaPrevista;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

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