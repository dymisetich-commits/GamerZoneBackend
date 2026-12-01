package cl.gamerzone.backend.repository;

import cl.gamerzone.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    Optional<Usuario> findByNombreIgnoreCase(String nombre);
    Optional<Usuario> findByRut(String rut);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRut(String rut);
}
