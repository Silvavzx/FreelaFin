package com.freelafin.service;

import com.freelafin.config.*;
import com.freelafin.dto.*;
import com.freelafin.exception.BusinessException;
import com.freelafin.model.Usuario;
import com.freelafin.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("E-mail já cadastrado: " + request.getEmail());
        }

        Usuario usuario = Usuario.builder()
            .nomeCompleto(request.getNomeCompleto())
            .email(request.getEmail())
            .senha(passwordEncoder.encode(request.getSenha()))
            .cnpj(request.getCnpj())
            .categoriaMei(request.getCategoriaMei() != null
                ? request.getCategoriaMei() : "SERVICOS")
            .build();

        usuarioRepository.save(usuario);

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getId());
        return AuthResponse.builder()
            .token(token)
            .tipo("Bearer")
            .usuarioId(usuario.getId())
            .nomeCompleto(usuario.getNomeCompleto())
            .email(usuario.getEmail())
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        String token = jwtUtil.generateToken(usuario.getEmail(), usuario.getId());
        return AuthResponse.builder()
            .token(token)
            .tipo("Bearer")
            .usuarioId(usuario.getId())
            .nomeCompleto(usuario.getNomeCompleto())
            .email(usuario.getEmail())
            .build();
    }
}