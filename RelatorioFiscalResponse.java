package com.freelafin.dto;

import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RelatorioFiscalResponse {
    private int ano;
    private int mes;
    private String mesNome;
    private BigDecimal faturamento;
    private BigDecimal impostosDAS;
    private BigDecimal irpfEstimado;
    private BigDecimal lucroLiquido;
    private String status; // MES_ATUAL, FINALIZADO, HISTORICO
    private String urlPdf;
}