package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PrevisaoCaixaService {

    private static final BigDecimal DAS_FIXO = new BigDecimal("71.00");

    private final NotaFiscalRepository nfeRepository;
    private final TarefaRepository tarefaRepository;

    public PrevisaoCaixaResponse getPrevisao(Long usuarioId) {
        LocalDate hoje = LocalDate.now();
        int ano = hoje.getYear();

        // Calcular média dos últimos 3 meses
        BigDecimal soma = BigDecimal.ZERO;
        List<PrevisaoCaixaResponse.PontoPrevisao> pontos = new ArrayList<>();
        Locale ptBR = new Locale("pt", "BR");

        for (int i = 2; i >= 0; i--) {
            LocalDate ref = hoje.minusMonths(i);
            BigDecimal fat = nfeRepository.calcularFaturamentoMes(usuarioId, ref.getYear(), ref.getMonthValue());
            soma = soma.add(fat);
            pontos.add(new PrevisaoCaixaResponse.PontoPrevisao(
                ref.getMonth().getDisplayName(TextStyle.FULL, ptBR).toUpperCase(),
                fat
            ));
        }

        BigDecimal media = soma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

        // Projeções para próximos 3 meses (crescimento linear 5%)
        BigDecimal projecao = media;
        for (int i = 1; i <= 3; i++) {
            LocalDate ref = hoje.plusMonths(i);
            projecao = projecao.multiply(new BigDecimal("1.05")).setScale(2, RoundingMode.HALF_UP);
            pontos.add(new PrevisaoCaixaResponse.PontoPrevisao(
                ref.getMonth().getDisplayName(TextStyle.FULL, ptBR).toUpperCase(),
                projecao
            ));
        }

        // Saldo projetado = soma dos próximos meses - DAS
        BigDecimal saldoProjetado = projecao.subtract(DAS_FIXO);

        // Crescimento em relação ao mês anterior
        BigDecimal mesAtual  = nfeRepository.calcularFaturamentoMes(usuarioId, ano, hoje.getMonthValue());
        BigDecimal mesAnterior = nfeRepository.calcularFaturamentoMes(usuarioId,
            hoje.minusMonths(1).getYear(), hoje.minusMonths(1).getMonthValue());
        double crescimento = mesAnterior.compareTo(BigDecimal.ZERO) > 0
            ? mesAtual.subtract(mesAnterior)
                      .multiply(BigDecimal.valueOf(100))
                      .divide(mesAnterior, 1, RoundingMode.HALF_UP)
                      .doubleValue()
            : 0.0;

        // Próximos vencimentos
        List<PrevisaoCaixaResponse.VencimentoProximo> vencimentos = new ArrayList<>();
        LocalDate vDAS = hoje.withDayOfMonth(Math.min(20, hoje.lengthOfMonth()));
        if (vDAS.isBefore(hoje)) vDAS = vDAS.plusMonths(1);
        vencimentos.add(PrevisaoCaixaResponse.VencimentoProximo.builder()
            .descricao("Imposto DAS (dia 20)")
            .valor(DAS_FIXO)
            .dataVencimento(vDAS)
            .diasRestantes((int) java.time.temporal.ChronoUnit.DAYS.between(hoje, vDAS))
            .tipo("FISCAL")
            .build());

        LocalDate vMEI = hoje.plusDays(15);
        vencimentos.add(PrevisaoCaixaResponse.VencimentoProximo.builder()
            .descricao("Parcela do MEI")
            .valor(new BigDecimal("67.00"))
            .dataVencimento(vMEI)
            .diasRestantes(15)
            .tipo("MEI")
            .build());

        return PrevisaoCaixaResponse.builder()
            .saldoProjetado(saldoProjetado)
            .crescimentoPercentual(crescimento)
            .pontos(pontos)
            .proximosVencimentos(vencimentos)
            .melhorMes("Agosto")
            .reservaPercentualMeta(94.0)
            .build();
    }
}