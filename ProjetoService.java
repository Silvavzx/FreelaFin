package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.exception.*;
import com.freelafin.model.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public List<ProjetoResponse> listarPorUsuario(Long usuarioId) {
        return projetoRepository.findByUsuarioIdOrderByDataEntregaAsc(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ProjetoResponse> listarAtivos(Long usuarioId) {
        return projetoRepository.findAtivos(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ProjetoResponse> listarPorCliente(Long clienteId, Long usuarioId) {
        return projetoRepository.findByClienteIdAndUsuarioId(clienteId, usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ProjetoResponse buscarPorId(Long id, Long usuarioId) {
        return toResponse(projetoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Projeto", id)));
    }

    @Transactional
    public ProjetoResponse criar(ProjetoRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(request.getClienteId(), usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));

        StatusProjeto status = request.getStatus() != null
            ? StatusProjeto.valueOf(request.getStatus()) : StatusProjeto.BRIEFING;

        Projeto projeto = Projeto.builder()
            .usuario(usuario)
            .cliente(cliente)
            .nome(request.getNome())
            .descricao(request.getDescricao())
            .status(status)
            .valorContrato(request.getValorContrato())
            .dataEntrega(request.getDataEntrega())
            .tipoPagamento(request.getTipoPagamento() != null ? request.getTipoPagamento() : "A_VISTA")
            .totalParcelas(request.getTotalParcelas())
            .build();

        return toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public ProjetoResponse atualizar(Long id, ProjetoRequest request, Long usuarioId) {
        Projeto projeto = projetoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));

        if (!projeto.getCliente().getId().equals(request.getClienteId())) {
            Cliente novoCliente = clienteRepository.findByIdAndUsuarioId(request.getClienteId(), usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));
            projeto.setCliente(novoCliente);
        }

        projeto.setNome(request.getNome());
        projeto.setDescricao(request.getDescricao());
        projeto.setValorContrato(request.getValorContrato());
        projeto.setDataEntrega(request.getDataEntrega());
        projeto.setTipoPagamento(request.getTipoPagamento());
        if (request.getStatus() != null)
            projeto.setStatus(StatusProjeto.valueOf(request.getStatus()));

        return toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public ProjetoResponse registrarPagamento(Long id, BigDecimal valor, Long usuarioId) {
        Projeto projeto = projetoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));

        BigDecimal novoValorPago = projeto.getValorPago().add(valor);
        if (novoValorPago.compareTo(projeto.getValorContrato()) > 0)
            throw new BusinessException("Valor pago supera o valor total do contrato.");

        projeto.setValorPago(novoValorPago);

        if (novoValorPago.compareTo(projeto.getValorContrato()) == 0)
            projeto.setStatus(StatusProjeto.CONCLUIDO);

        return toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public ProjetoResponse atualizarProgresso(Long id, int progresso, Long usuarioId) {
        if (progresso < 0 || progresso > 100)
            throw new BusinessException("Progresso deve ser entre 0 e 100.");

        Projeto projeto = projetoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));

        projeto.setProgresso(progresso);
        return toResponse(projetoRepository.save(projeto));
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        Projeto projeto = projetoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));
        projetoRepository.delete(projeto);
    }

    // ── Mapper ──────────────────────────────────────────────────
    public ProjetoResponse toResponse(Projeto p) {
        return ProjetoResponse.builder()
            .id(p.getId())
            .nome(p.getNome())
            .descricao(p.getDescricao())
            .clienteId(p.getCliente().getId())
            .clienteNome(p.getCliente().getRazaoSocial())
            .status(p.getStatus().name())
            .valorContrato(p.getValorContrato())
            .valorPago(p.getValorPago())
            .valorRestante(p.getValorRestante())
            .percentualPago(p.getPercentualPago())
            .progresso(p.getProgresso())
            .dataEntrega(p.getDataEntrega())
            .tipoPagamento(p.getTipoPagamento())
            .totalParcelas(p.getTotalParcelas())
            .parcelasPagas(p.getParcelasPagas())
            .criadoEm(p.getCriadoEm())
            .build();
    }
}