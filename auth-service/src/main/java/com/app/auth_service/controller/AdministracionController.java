package com.app.auth_service.controller;

import com.app.auth_service.dto.UsuarioResponse;
import com.app.auth_service.model.Usuario;
import com.app.auth_service.model.enums.Rol;
import com.app.auth_service.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/administracion")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdministracionController {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    public record Ficha(@NotBlank String nombre, @NotBlank @Email String email, @NotBlank String oficina,
                        @NotNull Rol rol, @Size(min=6) String password) {}
    private UsuarioResponse perfil(Usuario u) {
        return UsuarioResponse.builder().id(u.getId()).nombre(u.getNombre()).email(u.getEmail())
            .oficina(u.getOficina()).rol(u.getRol()).build();
    }
    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @GetMapping public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(this::perfil).toList(); }
    @GetMapping("/{id}") public UsuarioResponse detalle(@PathVariable Long id) { return perfil(buscar(id)); }
    private UsuarioResponse guardar(Usuario u, Ficha f) {
        if (usuarios.findByEmail(f.email()).filter(otro -> !otro.getId().equals(u.getId())).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo en uso");
        u.setNombre(f.nombre()); u.setEmail(f.email()); u.setOficina(f.oficina()); u.setRol(f.rol());
        if(f.password()!=null) u.setPassword(encoder.encode(f.password()));
        u.setRefreshHash(null); u.setRefreshFin(null);
        return perfil(usuarios.save(u));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody Ficha f) {
        if(f.password()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta contraseña");
        return guardar(new Usuario(), f);
    }
    @PutMapping("/{id}") public UsuarioResponse editar(@PathVariable Long id,@Valid @RequestBody Ficha f,@AuthenticationPrincipal Usuario actor) {
        if(id.equals(actor.getId()) && f.rol()!=Rol.ADMIN) throw new ResponseStatusException(HttpStatus.CONFLICT);
        return guardar(buscar(id),f);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void baja(@PathVariable Long id,@AuthenticationPrincipal Usuario actor) {
        if(id.equals(actor.getId())) throw new ResponseStatusException(HttpStatus.CONFLICT);
        usuarios.delete(buscar(id));
    }
}
