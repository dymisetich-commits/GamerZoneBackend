package cl.gamerzone.backend.repository;

import cl.gamerzone.backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> findByIdForUpdate(@Param("id") Long id);
    Optional<Producto> findByCodigoIgnoreCase(String codigo);
    List<Producto> findByCategoriaIgnoreCase(String categoria);
    boolean existsByCodigoIgnoreCase(String codigo);
}
