package cl.gamerzone.backend.controller;

import cl.gamerzone.backend.dto.ProductoDTO;
import cl.gamerzone.backend.dto.ProductoRequest;
import cl.gamerzone.backend.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "CatÃ¡logo de videojuegos y gestiÃ³n de inventario")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos con filtros opcionales de categorÃ­a y bÃºsqueda")
    public ResponseEntity<List<ProductoDTO>> listar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(productoService.listar(categoria, q));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un producto por ID")
    public ResponseEntity<ProductoDTO> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un nuevo videojuego (Solo Admin)")
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar datos o stock de un videojuego (Solo Admin)")
    public ResponseEntity<ProductoDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request
    ) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un videojuego del catÃ¡logo (Solo Admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/descontar-stock")
    public ResponseEntity<ProductoDTO> descontarStock(@PathVariable Long id, @RequestParam int cantidad) {
        return ResponseEntity.ok(productoService.ajustarStock(id, -cantidad));
    }

    @PostMapping("/{id}/restituir-stock")
    public ResponseEntity<ProductoDTO> restituirStock(@PathVariable Long id, @RequestParam int cantidad) {
        return ResponseEntity.ok(productoService.ajustarStock(id, cantidad));
    }
}
