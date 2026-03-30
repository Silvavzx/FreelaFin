package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final BigDecimal DAS_FIXO = new BigDecimal("71.00");
    private static final BigDecimal PERCENTUAL_PROLABORE = new BigDecimal("0.65");
    private static final BigDecimal PERCENTUAL_RESERVA   = new BigDecimal("0.20");

    private final NotaFiscalRepository nfeRepository;
    private final UsuarioRepository usuarioRepository;

    public DashboardResponse getDashboard(Long usuarioId) {
        LocalDate hoje = LocalDate.now();
        int mes = hoje.getMonthValue();
        int ano = hoje.getYear();

        BigDecimal bruto = nfeRepository.calcularFaturamentoMes(usuarioId, ano, mes);
        BigDecimal irpfEstimado = BigDecimal.ZERO; // simplificado
        BigDecimal impostos = DAS_FIXO.add(irpfEstimado);
        BigDecimal liquido  = bruto.subtract(impostos);

        BigDecimal proLabore = bruto.multiply(PERCENTUAL_PROLABORE)
            .setScale(2, RoundingMode.HALF_UP);
        BigDecimal reservaAtual = usuarioRepository.findById(usuarioId)
            .map(u -> u.getReservaEmergenciaAtual() != null
                ? u.getReservaEmergenciaAtual() : BigDecimal.ZERO)
            .orElse(BigDecimal.ZERO);
        BigDecimal reservaMeta  = usuarioRepository.findById(usuarioId)
            .map(u -> u.getReservaEmergenciaMeta() != null
                ? u.getReservaEmergenciaMeta() : new BigDecimal("10000.00"))
            .orElse(new BigDecimal("10000.00"));

        double reservaPerc = reservaMeta.compareTo(BigDecimal.ZERO) > 0
            ? reservaAtual.multiply(BigDecimal.valueOf(100))
                          .divide(reservaMeta, 1, RoundingMode.HALF_UP)
                          .doubleValue()
            : 0.0;

        BigDecimal metaMensal = usuarioRepository.findById(usuarioId)
            .map(u -> u.getFaturamentoMetaMensal() != null
                ? u.getFaturamentoMetaMensal() : new BigDecimal("15000.00"))
            .orElse(new BigDecimal("15000.00"));
        double percMeta = metaMensal.compareTo(BigDecimal.ZERO) > 0
            ? bruto.multiply(BigDecimal.valueOf(100))
                   .divide(metaMensal, 1, RoundingMode.HALF_UP)
                   .doubleValue()
            : 0.0;

        List<DashboardResponse.GastoCategoria> gastos = List.of(
            new DashboardResponse.GastoCategoria("Softwares & Ferramentas", new BigDecimal("450.00")),
            new DashboardResponse.GastoCategoria("Coworking",               new BigDecimal("800.00")),
            new DashboardResponse.GastoCategoria("Transporte",              new BigDecimal("290.00"))
        );

        return DashboardResponse.builder()
            .fluxoReceitaBruto(bruto)
            .fluxoReceitaLiquido(liquido)
            .percentualMetaMensal(percMeta)
            .impostosPagosMes(impostos)
            .economiaIA(new BigDecimal("1204.00")) // placeholder IA
            .proLaboreDisponivel(proLabore)
            .reservaEmergenciaAtual(reservaAtual)
            .reservaEmergenciaMeta(reservaMeta)
            .reservaPercentual(reservaPerc)
            .melhorMesPrevisto("Agosto")
            .distribuicaoGastos(gastos)
            .build();
    }
}