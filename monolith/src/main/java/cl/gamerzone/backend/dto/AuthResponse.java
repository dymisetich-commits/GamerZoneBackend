package cl.gamerzone.backend.dto;

public record AuthResponse(
        String token,
        String tipo,
        UsuarioDTO usuario
) {
}
