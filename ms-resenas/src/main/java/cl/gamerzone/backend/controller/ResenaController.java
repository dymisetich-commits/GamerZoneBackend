package cl.gamerzone.backend.controller;

import cl.gamerzone.backend.exception.ResourceNotFoundException;
import cl.gamerzone.backend.model.Resena;
import cl.gamerzone.backend.repository.ResenaRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resenas")
@Tag(name = "Reseñas", description = "Calificaciones y reseñas de videojuegos (Microservicio 4)")
public class ResenaController {
    private final ResenaRepository resenaRepository;
    private final RestClient catalogoClient;

    public ResenaController(ResenaRepository resenaRepository, RestClient.Builder restClientBuilder,
                            @Value("${services.catalogo.url}") String catalogoUrl) {
        this.resenaRepository = resenaRepository;
        this.catalogoClient = restClientBuilder.baseUrl(catalogoUrl).build();
    }

    public record ResenaRequest(@NotNull Long productoId, @Min(1) @Max(5) Integer calificacion, @NotBlank String comentario) {}

    @GetMapping
    @Operation(summary = "Listar todas las reseñas registradas")
    public ResponseEntity<List<Resena>> listarTodas() {
        return ResponseEntity.ok(resenaRepository.findAll());
    }

    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Listar reseñas y promedio de calificación de un videojuego")
    public ResponseEntity<Map<String, Object>> porProducto(@PathVariable Long productoId) {
        List<Resena> lista = resenaRepository.findByProductoIdOrderByFechaCreacionDesc(productoId);
        double promedio = lista.stream().mapToInt(Resena::getCalificacion).average().orElse(0.0);
        return ResponseEntity.ok(Map.of("productoId", productoId, "promedio", Math.round(promedio * 10.0) / 10.0, "total", lista.size(), "resenas", lista));
    }

    @PostMapping
    @Operation(summary = "Publicar una reseña verificando existencia del juego en ms-catalogo")
    public ResponseEntity<Resena> crear(Authentication auth, @RequestBody ResenaRequest req) {
        try {
            catalogoClient.get().uri("/api/productos/{id}", req.productoId()).retrieve().toBodilessEntity();
        } catch (Exception ex) {
            throw new ResourceNotFoundException("El videojuego con ID " + req.productoId() + " no existe en ms-catalogo.");
        }
        Resena res = new Resena();
        res.setProductoId(req.productoId());
        res.setUsuarioEmail(auth.getName());
        res.setCalificacion(req.calificacion());
        res.setComentario(req.comentario().trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(resenaRepository.save(res));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una reseña (Solo Admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        resenaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
