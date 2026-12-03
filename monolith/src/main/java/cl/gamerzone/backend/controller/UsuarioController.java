package cl.gamerzone.backend.controller;

import cl.gamerzone.backend.dto.*;
import cl.gamerzone.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "Administración de clientes, administradores y perfil propio")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todos los usuarios registrados (Solo Admin)")
    public ResponseEntity<List<UsuarioDTO>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un usuario o administrador (Solo Admin)")
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioCreateUpdateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un usuario por ID (Solo Admin)")
    public ResponseEntity<UsuarioDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioCreateUpdateRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

    @PutMapping("/perfil")
    @Operation(summary = "Actualizar el perfil del usuario autenticado")
    public ResponseEntity<AuthResponse> actualizarPerfil(
            Authentication authentication,
            @Valid @RequestBody PerfilUpdateRequest request
    ) {
        return ResponseEntity.ok(usuarioService.actualizarPerfilPropio(authentication.getName(), request));
    }

    @PatchMapping("/{id}/bloqueo")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Bloquear o desbloquear un usuario (Solo Admin)")
    public ResponseEntity<UsuarioDTO> cambiarBloqueo(
            @PathVariable Long id,
            @RequestBody(required = false) CambioBloqueoRequest request,
            Authentication authentication
    ) {
        Boolean bloqueado = request != null ? request.bloqueado() : null;
        return ResponseEntity.ok(usuarioService.cambiarBloqueo(id, bloqueado, authentication.getName()));
    }

    @PatchMapping("/{id}/rol")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambiar el rol de un usuario entre cliente y administrador (Solo Admin)")
    public ResponseEntity<UsuarioDTO> cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody CambioRolRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(usuarioService.cambiarRol(id, request.rol(), authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un usuario por ID (Solo Admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication authentication) {
        usuarioService.eliminar(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
