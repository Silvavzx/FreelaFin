package com.freelafin.service;

import com.freelafin.dto.*;
import com.freelafin.exception.*;
import com.freelafin.model.*;
import com.freelafin.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public List<ClienteResponse> listarPorUsuario(Long usuarioId) {
        return clienteRepository.findByUsuarioIdOrderByRazaoSocialAsc(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ClienteResponse> buscar(Long usuarioId, String termo) {
        return clienteRepository.buscarPorTermo(usuarioId, termo)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ClienteResponse buscarPorId(Long id, Long usuarioId) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        return toResponse(cliente);
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));

        Cliente cliente = Cliente.builder()
            .usuario(usuario)
            .razaoSocial(request.getRazaoSocial())
            .cnpjOuCpf(request.getCnpjOuCpf())
            .segmento(request.getSegmento())
            .emailContato(request.getEmailContato())
            .telefone(request.getTelefone())
            .responsavel(request.getResponsavel())
            .fotoPerfil(request.getFotoPerfil())
            .build();

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request, Long usuarioId) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));

        cliente.setRazaoSocial(request.getRazaoSocial());
        cliente.setCnpjOuCpf(request.getCnpjOuCpf());
        cliente.setSegmento(request.getSegmento());
        cliente.setEmailContato(request.getEmailContato());
        cliente.setTelefone(request.getTelefone());
        cliente.setResponsavel(request.getResponsavel());
        if (request.getFotoPerfil() != null) cliente.setFotoPerfil(request.getFotoPerfil());

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        clienteRepository.delete(cliente);
    }

    // ── Mapper ──────────────────────────────────────────────────
    private ClienteResponse toResponse(Cliente c) {
        return ClienteResponse.builder()
            .id(c.getId())
            .razaoSocial(c.getRazaoSocial())
            .cnpjOuCpf(c.getCnpjOuCpf())
            .segmento(c.getSegmento())
            .emailContato(c.getEmailContato())
            .telefone(c.getTelefone())
            .responsavel(c.getResponsavel())
            .fotoPerfil(c.getFotoPerfil())
            .totalRecebido(clienteRepository.calcularTotalRecebido(c.getId()))
            .pendentePagamento(clienteRepository.calcularPendentePagamento(c.getId()))
            .faturasAtrasadas(clienteRepository.contarFaturasAtrasadas(c.getId()))
            .criadoEm(c.getCriadoEm())
            .build();
    }
}