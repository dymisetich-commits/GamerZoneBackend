package cl.gamerzone.backend.controller;

import cl.gamerzone.backend.dto.BoletaCreateRequest;
import cl.gamerzone.backend.dto.BoletaDTO;
import cl.gamerzone.backend.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boletas")
@Tag(name = "Boletas y Ventas", description = "Emisión de boletas, historial, devoluciones y control de stock")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @PostMapping
    @Operation(summary = "Registrar una compra y emitir boleta electrónica descontando stock")
    public ResponseEntity<BoletaDTO> crear(
            Authentication authentication,
            @Valid @RequestBody BoletaCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(boletaService.crearBoleta(authentication.getName(), request));
    }

    @GetMapping("/mis-boletas")
    @Operation(summary = "Listar el historial de boletas del usuario autenticado")
    public ResponseEntity<List<BoletaDTO>> misBoletas(Authentication authentication) {
        return ResponseEntity.ok(boletaService.listarMisBoletas(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar todas las boletas con filtros por período y búsqueda (Solo Admin)")
    public ResponseEntity<List<BoletaDTO>> listarTodas(
            @RequestParam(required = false, defaultValue = "todos") String periodo,
            @RequestParam(required = false) String q
    ) {
        return ResponseEntity.ok(boletaService.listarTodas(periodo, q));
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar boletas de un usuario específico (Solo Admin)")
    public ResponseEntity<List<BoletaDTO>> listarPorUsuario(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(boletaService.listarPorUsuario(usuarioId));
    }

    @PatchMapping("/{id}/devolver")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar devolución de una boleta y restituir stock (Solo Admin)")
    public ResponseEntity<BoletaDTO> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(boletaService.devolverBoleta(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una boleta por ID (Solo Admin)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminarBoleta(id);
        return ResponseEntity.noContent().build();
    }
}
