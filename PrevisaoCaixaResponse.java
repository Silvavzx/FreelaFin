package com.freelafin.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PrevisaoCaixaResponse {
    private BigDecimal saldoProjetado;
    private double crescimentoPercentual;
    private List<PontoPrevisao> pontos;
    private List<VencimentoProximo> proximosVencimentos;
    private String melhorMes;
    private double reservaPercentualMeta;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PontoPrevisao {
        private String mes;
        private BigDecimal valor;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class VencimentoProximo {
        private String descricao;
        private BigDecimal valor;
        private LocalDate dataVencimento;
        private int diasRestantes;
        private String tipo;
    }
}