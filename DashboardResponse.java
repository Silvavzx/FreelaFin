package com.freelafin.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardResponse {
    private BigDecimal fluxoReceitaBruto;
    private BigDecimal fluxoReceitaLiquido;
    private double percentualMetaMensal;
    private BigDecimal impostosPagosMes;
    private BigDecimal economiaIA;
    private BigDecimal proLaboreDisponivel;
    private BigDecimal reservaEmergenciaAtual;
    private BigDecimal reservaEmergenciaMeta;
    private double reservaPercentual;
    private String melhorMesPrevisto;
    private List<GastoCategoria> distribuicaoGastos;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GastoCategoria {
        private String categoria;
        private BigDecimal valor;
    }
}