package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.ProductoDTO;
import cl.gamerzone.backend.dto.ProductoRequest;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void debeListarFiltrandoPorCategoriaYBusqueda() {
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setCodigo("GZ-0001");
        p1.setTitulo("Elden Ring");
        p1.setCategoria("RPG y Mundo Abierto");
        p1.setPlataforma("PC");
        p1.setPrecio(44990);
        p1.setStock(12);
        p1.setImagen("https://example.com/1.jpg");
        p1.setDescripcion("RPG de acción");

        Producto p2 = new Producto();
        p2.setId(2L);
        p2.setCodigo("GZ-0002");
        p2.setTitulo("Tekken 7");
        p2.setCategoria("Lucha");
        p2.setPlataforma("PC");
        p2.setPrecio(19990);
        p2.setStock(10);
        p2.setImagen("https://example.com/2.jpg");
        p2.setDescripcion("Combates 1v1");

        when(productoRepository.findAll()).thenReturn(List.of(p1, p2));

        List<ProductoDTO> resultado = productoService.listar("RPG y Mundo Abierto", "elden");
        assertEquals(1, resultado.size());
        assertEquals("Elden Ring", resultado.get(0).titulo());
    }

    @Test
    void debeLanzarExcepcionSiCodigoYaExisteAlCrear() {
        ProductoRequest req = new ProductoRequest(
                "GZ-0001", "Nuevo Juego", "Lucha", "PC", 19990, 5,
                "https://example.com/img.jpg", "Descripción"
        );
        when(productoRepository.existsByCodigoIgnoreCase("GZ-0001")).thenReturn(true);

        assertThrows(BusinessException.class, () -> productoService.crear(req));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void debeActualizarProductoExistente() {
        Producto existente = new Producto();
        existente.setId(1L);
        existente.setCodigo("GZ-0001");
        existente.setTitulo("Elden Ring");
        existente.setCategoria("RPG y Mundo Abierto");
        existente.setPlataforma("PC");
        existente.setPrecio(44990);
        existente.setStock(12);
        existente.setImagen("https://example.com/1.jpg");
        existente.setDescripcion("Desc");

        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoRequest req = new ProductoRequest(
                "GZ-0001", "Elden Ring Shadow", "RPG y Mundo Abierto", "PC / PS5", 49990, 20,
                "https://example.com/1.jpg", "Desc actualizada"
        );

        ProductoDTO actualizado = productoService.actualizar(1L, req);
        assertEquals("Elden Ring Shadow", actualizado.titulo());
        assertEquals(20, actualizado.stock());
    }
}
