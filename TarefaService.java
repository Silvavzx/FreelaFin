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
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;

    public List<TarefaResponse> listarPendentes(Long usuarioId) {
        return tarefaRepository.findByUsuarioIdAndConcluidaFalseOrderByDataVencimentoAsc(usuarioId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<TarefaResponse> listarCriticas(Long usuarioId) {
        return tarefaRepository.findCriticas(usuarioId, LocalDate.now())
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<TarefaResponse> listarPorCategoria(Long usuarioId, String categoria) {
        return tarefaRepository.findByUsuarioIdAndCategoria(usuarioId, CategoriaTarefa.valueOf(categoria))
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public TarefaResponse buscarPorId(Long id, Long usuarioId) {
        return toResponse(tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id)));
    }

    public long contarCriticas(Long usuarioId) {
        return tarefaRepository.contarCriticas(usuarioId, LocalDate.now());
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest request, Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Usuário", usuarioId));

        CategoriaTarefa categoria = request.getCategoria() != null
            ? CategoriaTarefa.valueOf(request.getCategoria()) : CategoriaTarefa.OUTRO;
        PrioridadeTarefa prioridade = request.getPrioridade() != null
            ? PrioridadeTarefa.valueOf(request.getPrioridade()) : PrioridadeTarefa.MEDIA;

        Tarefa tarefa = Tarefa.builder()
            .usuario(usuario)
            .titulo(request.getTitulo())
            .descricao(request.getDescricao())
            .categoria(categoria)
            .prioridade(prioridade)
            .dataVencimento(request.getDataVencimento())
            .numeroFatura(request.getNumeroFatura())
            .valorFatura(request.getValorFatura())
            .multaPrevista(request.getMultaPrevista())
            .build();

        if (request.getProjetoId() != null) {
            projetoRepository.findByIdAndUsuarioId(request.getProjetoId(), usuarioId)
                .ifPresent(tarefa::setProjeto);
        }

        return toResponse(tarefaRepository.save(tarefa));
    }

    @Transactional
    public TarefaResponse concluir(Long id, Long usuarioId) {
        Tarefa tarefa = tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id));

        if (Boolean.TRUE.equals(tarefa.getConcluida()))
            throw new BusinessException("Tarefa já foi concluída.");

        tarefa.setConcluida(true);
        tarefa.setConcluidaEm(LocalDateTime.now());
        return toResponse(tarefaRepository.save(tarefa));
    }

    @Transactional
    public TarefaResponse reabrir(Long id, Long usuarioId) {
        Tarefa tarefa = tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id));

        tarefa.setConcluida(false);
        tarefa.setConcluidaEm(null);
        return toResponse(tarefaRepository.save(tarefa));
    }

    @Transactional
    public void deletar(Long id, Long usuarioId) {
        Tarefa tarefa = tarefaRepository.findByIdAndUsuarioId(id, usuarioId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id));
        tarefaRepository.delete(tarefa);
    }

    // ── Mapper ──────────────────────────────────────────────────
    private TarefaResponse toResponse(Tarefa t) {
        return TarefaResponse.builder()
            .id(t.getId())
            .titulo(t.getTitulo())
            .descricao(t.getDescricao())
            .categoria(t.getCategoria().name())
            .prioridade(t.getPrioridade().name())
            .concluida(t.getConcluida())
            .projetoId(t.getProjeto() != null ? t.getProjeto().getId() : null)
            .projetoNome(t.getProjeto() != null ? t.getProjeto().getNome() : null)
            .dataVencimento(t.getDataVencimento())
            .concluidaEm(t.getConcluidaEm())
            .numeroFatura(t.getNumeroFatura())
            .valorFatura(t.getValorFatura())
            .multaPrevista(t.getMultaPrevista())
            .criadoEm(t.getCriadoEm())
            .build();
    }
}