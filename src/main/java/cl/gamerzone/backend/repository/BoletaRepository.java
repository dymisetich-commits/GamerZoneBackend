package cl.gamerzone.backend.repository;

import cl.gamerzone.backend.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByFechaEmisionDesc();
    List<Boleta> findByUsuarioIdOrderByFechaEmisionDesc(Long usuarioId);
    List<Boleta> findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(String email);
    Optional<Boleta> findByNumBoleta(Long numBoleta);
    boolean existsByNumBoleta(Long numBoleta);
}
