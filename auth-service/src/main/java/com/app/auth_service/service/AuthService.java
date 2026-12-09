package com.app.auth_service.service;

import com.app.auth_service.dto.AuthResponse;
import com.app.auth_service.dto.LoginRequest;
import com.app.auth_service.dto.RegisterRequest;
import com.app.auth_service.dto.UsuarioResponse;
import com.app.auth_service.model.Usuario;
import com.app.auth_service.model.enums.Rol;
import com.app.auth_service.repository.UsuarioRepository;
import com.app.auth_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado en Torre Central");
        }

        if (request.getRol() != Rol.ARRENDATARIO) throw new IllegalArgumentException("El registro público solo admite arrendatarios");
        if ( (request.getOficina() == null || request.getOficina().isBlank())) {
            throw new IllegalArgumentException("Un arrendatario debe indicar su oficina");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .oficina(request.getRol() == Rol.JEFE_MANTENIMIENTO ? "Administración Central" : request.getOficina())
                .rol(Rol.ARRENDATARIO)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        String jwtToken = jwtService.generateToken(guardado);

        return AuthResponse.builder()
                .token(jwtToken)
                .id(guardado.getId())
                .nombre(guardado.getNombre())
                .email(guardado.getEmail())
                .oficina(guardado.getOficina())
                .rol(guardado.getRol())
                .build();
    }

    @org.springframework.transaction.annotation.Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        return emitirSesion(usuario);
    }

    private AuthResponse emitirSesion(Usuario usuario) {
        String refresh = java.util.UUID.randomUUID().toString() + java.util.UUID.randomUUID();
        usuario.setRefreshHash(hash(refresh));
        usuario.setRefreshFin(java.time.Instant.now().plusSeconds(7 * 86400));
        usuarioRepository.save(usuario);
        String jwtToken = jwtService.generateToken(usuario);
        return AuthResponse.builder()
                .token(jwtToken).refreshToken(refresh)
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .oficina(usuario.getOficina())
                .rol(usuario.getRol())
                .build();
    }

    private String hash(String valor) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    @org.springframework.transaction.annotation.Transactional
    public AuthResponse renovar(String refresh) {
        Usuario usuario = usuarioRepository.findByRefreshHash(hash(refresh)).orElseThrow(
            () -> new org.springframework.security.authentication.BadCredentialsException("Sesión vencida"));
        if (usuario.getRefreshFin() == null || !usuario.getRefreshFin().isAfter(java.time.Instant.now()))
            throw new org.springframework.security.authentication.BadCredentialsException("Sesión vencida");
        return emitirSesion(usuario);
    }

    @org.springframework.transaction.annotation.Transactional
    public void revocar(String refresh) {
        usuarioRepository.findByRefreshHash(hash(refresh)).ifPresent(u -> {
            u.setRefreshHash(null);
            u.setRefreshFin(null);
        });
    }

    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll().stream()
                .map(u -> UsuarioResponse.builder()
                        .id(u.getId())
                        .nombre(u.getNombre())
                        .email(u.getEmail())
                        .oficina(u.getOficina())
                        .rol(u.getRol())
                        .build())
                .toList();
    }
}