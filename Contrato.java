package com.freelafin.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "contratos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    // ex: "DOC-2024-082"
    @Column(unique = true)
    private String numeroDocumento;

    // ex: "SERVICE", "NDA", "ADDENDUM"
    private String tipoContrato;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatusContrato status = StatusContrato.DRAFT;

    private LocalDate dataAssinatura;
    private LocalDate dataVencimento;

    // URL do arquivo do contrato
    private String urlArquivo;
    private String nomeArquivo;

    private String observacoes;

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