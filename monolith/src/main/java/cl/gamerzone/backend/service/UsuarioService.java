package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.*;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.exception.ResourceNotFoundException;
import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;
import cl.gamerzone.backend.repository.UsuarioRepository;
import cl.gamerzone.backend.util.RutValidator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthService authService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authService = authService;
    }

    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioDTO::fromEntity)
                .toList();
    }

    public UsuarioDTO crear(UsuarioCreateUpdateRequest req) {
        String emailNorm = req.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNorm)) {
            throw new BusinessException("Ya existe una cuenta registrada con el correo " + emailNorm);
        }
        if (req.password() == null || req.password().isBlank()) {
            throw new BusinessException("La contraseña inicial es obligatoria.");
        }

        Usuario u = new Usuario();
        u.setRut(RutValidator.esValido(req.rut()) ? RutValidator.formatear(req.rut()) : req.rut().trim());
        u.setNombre(req.nombre().trim());
        u.setEmail(emailNorm);
        u.setDireccion(req.direccion() != null ? req.direccion().trim() : "");
        u.setRegion(req.region());
        u.setProvincia(req.provincia());
        u.setComuna(req.comuna());
        u.setBloqueado(Boolean.TRUE.equals(req.bloqueado()));
        u.setRol(RolUsuario.fromFrontend(req.rol()));
        u.setEsAdminPrincipal(false);
        u.setPassword(passwordEncoder.encode(req.password().trim()));

        return UsuarioDTO.fromEntity(usuarioRepository.save(u));
    }

    public UsuarioDTO actualizar(Long id, UsuarioCreateUpdateRequest req) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        String emailNorm = req.email().trim().toLowerCase();
        if (!emailNorm.equalsIgnoreCase(u.getEmail()) && usuarioRepository.existsByEmailIgnoreCase(emailNorm)) {
            throw new BusinessException("Ya existe una cuenta registrada con el correo " + emailNorm);
        }

        u.setRut(RutValidator.esValido(req.rut()) ? RutValidator.formatear(req.rut()) : req.rut().trim());
        u.setNombre(req.nombre().trim());
        u.setEmail(emailNorm);
        u.setDireccion(req.direccion() != null ? req.direccion().trim() : "");
        u.setRegion(req.region());
        u.setProvincia(req.provincia());
        u.setComuna(req.comuna());

        if (!u.isEsAdminPrincipal()) {
            if (req.bloqueado() != null) {
                u.setBloqueado(req.bloqueado());
            }
            if (req.rol() != null && !req.rol().isBlank()) {
                u.setRol(RolUsuario.fromFrontend(req.rol()));
            }
        }

        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.password().trim()));
        }

        return UsuarioDTO.fromEntity(usuarioRepository.save(u));
    }

    public AuthResponse actualizarPerfilPropio(String emailAutenticado, PerfilUpdateRequest req) {
        Usuario u = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        String nuevoEmail = req.email().trim().toLowerCase();
        if (!nuevoEmail.equalsIgnoreCase(u.getEmail()) && usuarioRepository.existsByEmailIgnoreCase(nuevoEmail)) {
            throw new BusinessException("El correo " + nuevoEmail + " ya está en uso por otra cuenta.");
        }

        u.setNombre(req.nombre().trim());
        u.setEmail(nuevoEmail);
        u.setDireccion(req.direccion() != null ? req.direccion().trim() : "");
        u.setRegion(req.region());
        u.setProvincia(req.provincia());
        u.setComuna(req.comuna());

        if (req.password() != null && !req.password().isBlank()) {
            u.setPassword(passwordEncoder.encode(req.password().trim()));
        }

        Usuario guardado = usuarioRepository.save(u);
        return authService.generarRespuestaAuth(guardado);
    }

    public UsuarioDTO cambiarBloqueo(Long id, Boolean bloqueado, String emailAutenticado) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        if (u.isEsAdminPrincipal() || u.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new BusinessException("No puedes bloquear al Administrador Principal ni tu propia cuenta activa.");
        }

        boolean nuevoEstado = bloqueado != null ? bloqueado : !u.isBloqueado();
        u.setBloqueado(nuevoEstado);
        return UsuarioDTO.fromEntity(usuarioRepository.save(u));
    }

    public UsuarioDTO cambiarRol(Long id, String rol, String emailAutenticado) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        if (u.isEsAdminPrincipal() || u.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new BusinessException("No puedes modificar el rol del Administrador Principal ni de tu cuenta activa.");
        }

        u.setRol(RolUsuario.fromFrontend(rol));
        return UsuarioDTO.fromEntity(usuarioRepository.save(u));
    }

    public void eliminar(Long id, String emailAutenticado) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));

        if (u.isEsAdminPrincipal() || u.getEmail().equalsIgnoreCase(emailAutenticado)) {
            throw new BusinessException("No puedes eliminar al Administrador Principal ni la cuenta con sesión activa.");
        }

        usuarioRepository.delete(u);
    }
}
