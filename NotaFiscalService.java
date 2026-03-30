package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.exception.*;
import com.freelafin.model.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotaFiscalService {

    private final NotaFiscalRepository nfeRepository;
    private final ClienteRepository clienteRepository;
    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<NotaFiscalResponse> listarPorUsuario(Long usuarioId) {
        return nfeRepository.findByUsuarioIdOrderByDataEmissaoDesc(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<NotaFiscalResponse> listarPorCliente(Long clienteId) {
        return nfeRepository.findByClienteIdOrderByDataEmissaoDesc(clienteId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public NotaFiscalResponse buscarPorId(Long id, Long usuarioId) {
        return toResponse(nfeRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Nota Fiscal", id)));
    }

    @Transactional
    public NotaFiscalResponse emitir(NotaFiscalRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(request.getClienteId(), usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", request.getClienteId()));

        int ano = LocalDate.now().getYear();
        long seq = nfeRepository.contarNfeNoAno(usuarioId, ano) + 1;
        String numero = String.format("%d%04d", ano, seq);

        NotaFiscal nfe = NotaFiscal.builder()
            .usuario(usuario)
            .cliente(cliente)
            .numero(numero)
            .valor(request.getValor())
            .descricaoServico(request.getDescricaoServico())
            .status(StatusNfe.EMITIDA)
            .dataEmissao(request.getDataEmissao() != null ? request.getDataEmissao() : LocalDate.now())
            .dataVencimento(request.getDataVencimento())
            .build();

        if (request.getProjetoId() != null) {
            projetoRepository.findByIdAndUsuarioId(request.getProjetoId(), usuarioId)
                .ifPresent(nfe::setProjeto);
        }

        return toResponse(nfeRepository.save(nfe));
    }

    @Transactional
    public NotaFiscalResponse registrarPagamento(Long id, Long usuarioId) {
        NotaFiscal nfe = nfeRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Nota Fiscal", id));

        if (nfe.getStatus() != StatusNfe.EMITIDA)
            throw new BusinessException("Apenas NF-e emitidas podem ser marcadas como pagas.");

        nfe.setDataPagamento(LocalDate.now());
        return toResponse(nfeRepository.save(nfe));
    }

    @Transactional
    public NotaFiscalResponse cancelar(Long id, Long usuarioId) {
        NotaFiscal nfe = nfeRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Nota Fiscal", id));

        if (nfe.getStatus() == StatusNfe.CANCELADA)
            throw new BusinessException("NF-e já cancelada.");

        nfe.setStatus(StatusNfe.CANCELADA);
        return toResponse(nfeRepository.save(nfe));
    }

    // ── Mapper ──────────────────────────────────────────────────
    private NotaFiscalResponse toResponse(NotaFiscal nfe) {
        return NotaFiscalResponse.builder()
            .id(nfe.getId())
            .numero(nfe.getNumero())
            .clienteId(nfe.getCliente().getId())
            .clienteNome(nfe.getCliente().getRazaoSocial())
            .projetoId(nfe.getProjeto() != null ? nfe.getProjeto().getId() : null)
            .projetoNome(nfe.getProjeto() != null ? nfe.getProjeto().getNome() : null)
            .valor(nfe.getValor())
            .descricaoServico(nfe.getDescricaoServico())
            .status(nfe.getStatus().name())
            .dataEmissao(nfe.getDataEmissao())
            .dataVencimento(nfe.getDataVencimento())
            .dataPagamento(nfe.getDataPagamento())
            .urlDocumento(nfe.getUrlDocumento())
            .criadoEm(nfe.getCriadoEm())
            .build();
    }
}