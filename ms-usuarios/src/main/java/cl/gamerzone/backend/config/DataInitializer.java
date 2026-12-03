package cl.gamerzone.backend.config;

import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;
import cl.gamerzone.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

        private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String customerPassword;
    private final String adminPassword;

    public DataInitializer(
                        UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.seed.customer-password:}") String customerPassword,
            @Value("${app.seed.admin-password:}") String adminPassword
    ) {
                this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.customerPassword = customerPassword;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedUsuarios();
            }

    private void seedUsuarios() {
        if (!customerPassword.isBlank() && !usuarioRepository.existsByEmailIgnoreCase("carlos.mendoza@gmail.com")) {
            Usuario cliente = new Usuario();
            cliente.setRut("18.765.432-1");
            cliente.setNombre("Carlos Mendoza");
            cliente.setEmail("carlos.mendoza@gmail.com");
            cliente.setPassword(passwordEncoder.encode(customerPassword));
            cliente.setDireccion("Av. Providencia 1234");
            cliente.setComuna("Providencia");
            cliente.setProvincia("Santiago");
            cliente.setRegion("RegiÃ³n Metropolitana de Santiago");
            cliente.setBloqueado(false);
            cliente.setRol(RolUsuario.USUARIO);
            cliente.setEsAdminPrincipal(false);
            usuarioRepository.save(cliente);
        }

        if (!adminPassword.isBlank() && !usuarioRepository.existsByEmailIgnoreCase("admin@gamerzone.cl")) {
            Usuario admin = new Usuario();
            admin.setRut("11.111.111-1");
            admin.setNombre("Administrador Principal");
            admin.setEmail("admin@gamerzone.cl");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setDireccion("Av. Providencia 1234");
            admin.setComuna("Santiago");
            admin.setProvincia("Santiago");
            admin.setRegion("RegiÃ³n Metropolitana de Santiago");
            admin.setBloqueado(false);
            admin.setRol(RolUsuario.ADMIN);
            admin.setEsAdminPrincipal(true);
            usuarioRepository.save(admin);
        }
    }

    }

