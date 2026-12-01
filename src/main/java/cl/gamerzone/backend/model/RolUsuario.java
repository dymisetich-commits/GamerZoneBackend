package cl.gamerzone.backend.model;

public enum RolUsuario {
    USUARIO,
    ADMIN;

    public String toFrontendRol() {
        return this == ADMIN ? "admin" : "usuario";
    }

    public static RolUsuario fromFrontend(String rol) {
        if (rol == null) {
            return USUARIO;
        }
        String norm = rol.trim().toLowerCase();
        if ("admin".equals(norm) || "administrador".equals(norm)) {
            return ADMIN;
        }
        return USUARIO;
    }
}
