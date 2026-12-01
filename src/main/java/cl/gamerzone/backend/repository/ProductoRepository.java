package cl.gamerzone.backend.repository;

import cl.gamerzone.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigoIgnoreCase(String codigo);
    List<Producto> findByCategoriaIgnoreCase(String categoria);
    boolean existsByCodigoIgnoreCase(String codigo);
}
