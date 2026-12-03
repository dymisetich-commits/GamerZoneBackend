package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.AuthRequest;
import cl.gamerzone.backend.dto.AuthResponse;
import cl.gamerzone.backend.dto.RegisterRequest;
import cl.gamerzone.backend.dto.UsuarioDTO;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.exception.ResourceNotFoundException;
import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;
import cl.gamerzone.backend.repository.UsuarioRepository;
import cl.gamerzone.backend.security.CustomUserDetailsService;
import cl.gamerzone.backend.security.JwtService;
import cl.gamerzone.backend.util.RutValidator;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse login(AuthRequest request) {
        String idTrim = request.identificador().trim();
        String idLower = idTrim.toLowerCase();
        String rutNorm = RutValidator.normalizar(idTrim);

        Optional<Usuario> encontrado = usuarioRepository.findByEmailIgnoreCase(idLower);
        if (encontrado.isEmpty()) {
            encontrado = usuarioRepository.findByNombreIgnoreCase(idTrim);
        }
        if (encontrado.isEmpty() && rutNorm.length() >= 7) {
            encontrado = usuarioRepository.findAll().stream()
                    .filter(u -> RutValidator.normalizar(u.getRut()).equals(rutNorm))
                    .findFirst();
        }

        Usuario usuario = encontrado.orElseThrow(
                () -> new BadCredentialsException("El usuario o correo electrónico no se encuentra registrado.")
        );

        if (usuario.isBloqueado()) {
            throw new BusinessException("Tu cuenta se encuentra bloqueada por un administrador.");
        }

        if (!passwordEncoder.matches(request.password().trim(), usuario.getPassword())) {
            throw new BadCredentialsException("Contraseña incorrecta. Por favor inténtalo de nuevo.");
        }

        return generarRespuestaAuth(usuario);
    }

    public AuthResponse register(RegisterRequest request) {
        if (!RutValidator.esValido(request.rut())) {
            throw new BusinessException("El R.U.T. ingresado no es válido en Chile.");
        }

        String emailNorm = request.email().trim().toLowerCase();
        String rutFormateado = RutValidator.formatear(request.rut());
        String rutNorm = RutValidator.normalizar(rutFormateado);

        if (usuarioRepository.existsByEmailIgnoreCase(emailNorm)) {
            throw new BusinessException("Este correo electrónico ya se encuentra registrado.");
        }

        boolean rutExiste = usuarioRepository.findAll().stream()
                .anyMatch(u -> RutValidator.normalizar(u.getRut()).equals(rutNorm));
        if (rutExiste) {
            throw new BusinessException("Este R.U.T. ya se encuentra registrado.");
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.nombre().trim());
        nuevo.setRut(rutFormateado);
        nuevo.setEmail(emailNorm);
        nuevo.setDireccion(request.direccion().trim());
        nuevo.setRegion(request.region());
        nuevo.setProvincia(request.provincia());
        nuevo.setComuna(request.comuna());
        nuevo.setPassword(passwordEncoder.encode(request.password().trim()));
        nuevo.setBloqueado(false);
        nuevo.setRol(RolUsuario.USUARIO);
        nuevo.setEsAdminPrincipal(false);

        Usuario guardado = usuarioRepository.save(nuevo);
        return generarRespuestaAuth(guardado);
    }

    public UsuarioDTO obtenerPerfil(String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));
        return UsuarioDTO.fromEntity(usuario);
    }

    public AuthResponse generarRespuestaAuth(Usuario usuario) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(usuario.getEmail());
        String token = jwtService.generateToken(
                userDetails,
                Map.of(
                        "userId", usuario.getId(),
                        "rol", usuario.getRol().toFrontendRol(),
                        "nombre", usuario.getNombre()
                )
        );
        return new AuthResponse(token, "Bearer", UsuarioDTO.fromEntity(usuario));
    }
}
