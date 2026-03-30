package com.freelafin.service;

import com.freelafin.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Simulador de Impostos MEI.
 *
 * Regras de negócio:
 *  - DAS fixo mensal: R$ 71,00 (Previdência + ICMS/ISS)
 *  - IRPF: incide sobre lucro tributável (faturamento - parcela isenta)
 *  - MEI Prestador de Serviços: isenção de 32% do faturamento (lucro presumido)
 *  - MEI Comércio/Indústria: isenção de 8% do faturamento
 *  - Faixa IRPF 7,5%: R$ 2.259,21 – R$ 2.828,65 (- deduções)
 *  - Abaixo de R$ 2.259,21 de lucro tributável: isento de IRPF
 *  - Limite anual MEI: R$ 81.000,00
 */
@Service
public class SimuladorMEIService {

    @Value("${freelafin.mei.limite-anual}")
    private BigDecimal limiteAnual;

    @Value("${freelafin.mei.limite-mensal}")
    private BigDecimal limiteMensal;

    @Value("${freelafin.mei.das-fixo}")
    private BigDecimal dasFixo;

    @Value("${freelafin.mei.percentual-presuncao-servicos}")
    private BigDecimal percentualPresuncaoServicos;

    @Value("${freelafin.mei.aliquota-irpf}")
    private BigDecimal aliquotaIRPF;

    @Value("${freelafin.mei.deducao-irpf}")
    private BigDecimal deducaoIRPF;

    private static final BigDecimal BASE_ISENCAO_IRPF = new BigDecimal("2259.20");
    private static final BigDecimal PERCENTUAL_PRESUNCAO_COMERCIO = new BigDecimal("0.08");

    public SimuladorResponse simular(SimuladorRequest request) {
        BigDecimal faturamento = request.getFaturamentoMensal();
        String categoria = request.getCategoriaMei() != null
            ? request.getCategoriaMei().toUpperCase() : "SERVICOS";

        // 1. Parcela isenta (lucro presumido)
        BigDecimal percentualIsencao = categoria.equals("SERVICOS")
            ? percentualPresuncaoServicos : PERCENTUAL_PRESUNCAO_COMERCIO;
        BigDecimal isencaoLucroPresumido = faturamento
            .multiply(percentualIsencao)
            .setScale(2, RoundingMode.HALF_UP);

        // 2. Lucro tributável = Faturamento - DAS - Isenção
        BigDecimal lucroTributavel = faturamento
            .subtract(dasFixo)
            .subtract(isencaoLucroPresumido);

        // 3. IRPF estimado
        BigDecimal irpf = BigDecimal.ZERO;
        if (lucroTributavel.compareTo(BASE_ISENCAO_IRPF) > 0) {
            irpf = lucroTributavel
                .multiply(aliquotaIRPF)
                .subtract(deducaoIRPF)
                .setScale(2, RoundingMode.HALF_UP);
            if (irpf.compareTo(BigDecimal.ZERO) < 0) irpf = BigDecimal.ZERO;
        }

        // 4. Lucro líquido = Faturamento - DAS - IRPF
        BigDecimal lucroLiquido = faturamento
            .subtract(dasFixo)
            .subtract(irpf)
            .setScale(2, RoundingMode.HALF_UP);

        boolean dentroDeLimite = faturamento.compareTo(limiteMensal) <= 0;

        String mensagem = gerarMensagemGestao(faturamento, irpf, dentroDeLimite, categoria);

        return SimuladorResponse.builder()
            .faturamentoMensal(faturamento)
            .dasFixo(dasFixo)
            .irpfEstimado(irpf)
            .lucroLiquidoEstimado(lucroLiquido)
            .isencaoLucroPresumido(isencaoLucroPresumido)
            .limiteAnualMEI(limiteAnual)
            .limiteMensalMEI(limiteMensal)
            .dentroLimiteMEI(dentroDeLimite)
            .categoriaMei(categoria)
            .mensagemGestao(mensagem)
            .build();
    }

    private String gerarMensagemGestao(BigDecimal fat, BigDecimal irpf,
                                        boolean dentroLimite, String categoria) {
        if (!dentroLimite) {
            return "⚠️ Atenção: faturamento acima do limite mensal MEI (R$ 6.750,00). " +
                   "Considere migrar para ME/EPP para evitar desenquadramento.";
        }
        if (irpf.compareTo(BigDecimal.ZERO) == 0) {
            return "✅ Neste faturamento, você está 100% isento de IRPF devido à " +
                   "regra de presunção de lucro para MEI Prestador de Serviços.";
        }
        return "💡 Dica: projetos parcelados tendem a ter maior taxa de fechamento " +
               "para contratos acima de R$ 2.000,00.";
    }
}