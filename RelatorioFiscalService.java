package com.freelafin.service;

import com.freelafin.dto.RelatorioFiscalResponse;
import com.freelafin.repository.NotaFiscalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RelatorioFiscalService {

    private static final BigDecimal DAS_FIXO = new BigDecimal("71.00");
    private static final BigDecimal PERCENTUAL_PRESUNCAO = new BigDecimal("0.32");
    private static final BigDecimal BASE_ISENCAO = new BigDecimal("2259.20");
    private static final BigDecimal ALIQUOTA_IRPF = new BigDecimal("0.075");
    private static final BigDecimal DEDUCAO_IRPF  = new BigDecimal("169.44");

    private final NotaFiscalRepository nfeRepository;

    public List<RelatorioFiscalResponse> listar(Long usuarioId, int ano) {
        List<RelatorioFiscalResponse> relatorios = new ArrayList<>();
        LocalDate hoje = LocalDate.now();
        Locale ptBR = new Locale("pt", "BR");

        for (int mes = hoje.getMonthValue(); mes >= 1; mes--) {
            BigDecimal fat = nfeRepository.calcularFaturamentoMes(usuarioId, ano, mes);
            BigDecimal lucroTributavel = fat.subtract(DAS_FIXO)
                .subtract(fat.multiply(PERCENTUAL_PRESUNCAO));

            BigDecimal irpf = BigDecimal.ZERO;
            if (lucroTributavel.compareTo(BASE_ISENCAO) > 0) {
                irpf = lucroTributavel.multiply(ALIQUOTA_IRPF).subtract(DEDUCAO_IRPF)
                    .setScale(2, RoundingMode.HALF_UP).max(BigDecimal.ZERO);
            }

            BigDecimal lucroLiq = fat.subtract(DAS_FIXO).subtract(irpf)
                .setScale(2, RoundingMode.HALF_UP);

            String status;
            if (mes == hoje.getMonthValue()) status = "MES_ATUAL";
            else if (mes == hoje.getMonthValue() - 1) status = "FINALIZADO";
            else status = "HISTORICO";

            LocalDate ref = LocalDate.of(ano, mes, 1);
            String nomeMes = ref.getMonth().getDisplayName(TextStyle.FULL, ptBR);
            nomeMes = Character.toUpperCase(nomeMes.charAt(0)) + nomeMes.substring(1);

            relatorios.add(RelatorioFiscalResponse.builder()
                .ano(ano)
                .mes(mes)
                .mesNome(nomeMes + " " + ano)
                .faturamento(fat)
                .impostosDAS(DAS_FIXO)
                .irpfEstimado(irpf)
                .lucroLiquido(lucroLiq)
                .status(status)
                .build());
        }
        return relatorios;
    }
}