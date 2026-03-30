package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.exception.*;
import com.freelafin.model.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContratoService {

    private final ContratoRepository contratoRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public List<ContratoResponse> listarPorUsuario(Long usuarioId) {
        return contratoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ContratoResponse> buscar(Long usuarioId, String termo) {
        return contratoRepository.buscarPorTermo(usuarioId, termo)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ContratoResponse buscarPorId(Long id, Long usuarioId) {
        return toResponse(contratoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Contrato", id)));
    }

    /** Pipeline summary: signed, awaiting, total */
    public Map<String, Long> resumoPipeline(Long usuarioId) {
        long signed   = contratoRepository.countByUsuarioIdAndStatus(usuarioId, StatusContrato.SIGNED);
        long pending  = contratoRepository.countByUsuarioIdAndStatus(usuarioId, StatusContrato.PENDING);
        long draft    = contratoRepository.countByUsuarioIdAndStatus(usuarioId, StatusContrato.DRAFT);
        long total    = contratoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuarioId).size();
        return Map.of("signed", signed, "awaiting", pending + draft, "total", total);
    }

    @Transactional
    public ContratoResponse criar(ContratoRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(request.getClienteId(), usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));

        long count = contratoRepository.findByUsuarioIdOrderByCriadoEmDesc(usuarioId).size() + 1;
        String numero = String.format("DOC-%d-%03d", LocalDate.now().getYear(), count);

        StatusContrato status = request.getStatus() != null
            ? StatusContrato.valueOf(request.getStatus()) : StatusContrato.DRAFT;

        Contrato contrato = Contrato.builder()
            .usuario(usuario)
            .cliente(cliente)
            .numeroDocumento(numero)
            .tipoContrato(request.getTipoContrato())
            .status(status)
            .dataAssinatura(request.getDataAssinatura())
            .dataVencimento(request.getDataVencimento())
            .urlArquivo(request.getUrlArquivo())
            .nomeArquivo(request.getNomeArquivo())
            .observacoes(request.getObservacoes())
            .build();

        return toResponse(contratoRepository.save(contrato));
    }

    @Transactional
    public ContratoResponse atualizarStatus(Long id, String novoStatus, Long usuarioId) {
        Contrato contrato = contratoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Contrato", id));
        contrato.setStatus(StatusContrato.valueOf(novoStatus));
        return toResponse(contratoRepository.save(contrato));
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        Contrato contrato = contratoRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Contrato", id));
        contratoRepository.delete(contrato);
    }

    // ── Mapper ──────────────────────────────────────────────────
    private ContratoResponse toResponse(Contrato c) {
        return ContratoResponse.builder()
            .id(c.getId())
            .numeroDocumento(c.getNumeroDocumento())
            .clienteId(c.getCliente().getId())
            .clienteNome(c.getCliente().getRazaoSocial())
            .tipoContrato(c.getTipoContrato())
            .status(c.getStatus().name())
            .dataAssinatura(c.getDataAssinatura())
            .dataVencimento(c.getDataVencimento())
            .urlArquivo(c.getUrlArquivo())
            .nomeArquivo(c.getNomeArquivo())
            .criadoEm(c.getCriadoEm())
            .build();
    }
}