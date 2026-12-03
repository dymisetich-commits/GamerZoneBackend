package cl.gamerzone.backend.dto;

import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;

public record UsuarioDTO(
        Long id,
        String rut,
        String nombre,
        String email,
        String direccion,
        String region,
        String provincia,
        String comuna,
        boolean bloqueado,
        String rol,
        boolean esAdmin,
        boolean esAdminPrincipal
) {
    public static UsuarioDTO fromEntity(Usuario u) {
        boolean admin = u.getRol() == RolUsuario.ADMIN;
        return new UsuarioDTO(
                u.getId(),
                u.getRut(),
                u.getNombre(),
                u.getEmail(),
                u.getDireccion(),
                u.getRegion(),
                u.getProvincia(),
                u.getComuna(),
                u.isBloqueado(),
                u.getRol().toFrontendRol(),
                admin,
                u.isEsAdminPrincipal()
        );
    }
}
