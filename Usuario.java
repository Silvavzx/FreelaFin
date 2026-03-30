package com.freelafin.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    private String nomeCompleto;

    private String cnpj;       // CNPJ MEI
    private String cpf;
    private String telefone;
    private String fotoPerfil; // URL ou base64

    // Configuração MEI
    @Column(name = "categoria_mei")
    private String categoriaMei; // ex: "SERVICOS", "COMERCIO", "INDUSTRIA"

    @Column(name = "faturamento_meta_mensal", precision = 10, scale = 2)
    private BigDecimal faturamentoMetaMensal;

    @Column(name = "reserva_emergencia_meta", precision = 10, scale = 2)
    private BigDecimal reservaEmergenciaMeta;

    @Column(name = "reserva_emergencia_atual", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal reservaEmergenciaAtual = BigDecimal.ZERO;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cliente> clientes;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Projeto> projetos;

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