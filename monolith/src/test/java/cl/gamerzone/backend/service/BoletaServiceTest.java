package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.BoletaCreateRequest;
import cl.gamerzone.backend.dto.BoletaDTO;
import cl.gamerzone.backend.dto.BoletaItemRequest;
import cl.gamerzone.backend.dto.DatosEntregaDTO;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.model.Boleta;
import cl.gamerzone.backend.model.EstadoBoleta;
import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.model.Usuario;
import cl.gamerzone.backend.repository.BoletaRepository;
import cl.gamerzone.backend.repository.ProductoRepository;
import cl.gamerzone.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private BoletaService boletaService;

    @Test
    void debeCrearBoletaDescontandoStockYCalculandoIva() {
        Usuario cliente = new Usuario();
        cliente.setId(1L);
        cliente.setNombre("Carlos Mendoza");
        cliente.setEmail("carlos.mendoza@gmail.com");
        cliente.setRut("18.765.432-1");
        cliente.setRol(RolUsuario.USUARIO);

        Producto prod = new Producto();
        prod.setId(5L);
        prod.setCodigo("GZ-0005");
        prod.setTitulo("Elden Ring");
        prod.setCategoria("RPG y Mundo Abierto");
        prod.setPrecio(40000);
        prod.setStock(10);
        prod.setImagen("https://example.com/elden.jpg");

        when(usuarioRepository.findByEmailIgnoreCase("carlos.mendoza@gmail.com")).thenReturn(Optional.of(cliente));
        when(productoRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(prod));
        when(boletaRepository.existsByNumBoleta(anyLong())).thenReturn(false);
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });

        BoletaCreateRequest request = new BoletaCreateRequest(
                List.of(new BoletaItemRequest(5L, 2)),
                new DatosEntregaDTO("Av. Providencia 1234", "Región Metropolitana de Santiago", "Santiago", "Providencia", null, null)
        );

        BoletaDTO dto = boletaService.crearBoleta("carlos.mendoza@gmail.com", request);

        assertEquals(8, prod.getStock());
        assertEquals(80000, dto.total());
        assertEquals(dto.total(), dto.montoNeto() + dto.montoIva());
        assertEquals("Emitida", dto.estado());
    }

    @Test
    void debeRechazarCompraSiStockEsInsuficiente() {
        Usuario cliente = new Usuario();
        cliente.setEmail("carlos.mendoza@gmail.com");
        Producto prod = new Producto();
        prod.setId(11L);
        prod.setTitulo("Half-Life 3");
        prod.setStock(1);
        prod.setPrecio(59990);

        when(usuarioRepository.findByEmailIgnoreCase("carlos.mendoza@gmail.com")).thenReturn(Optional.of(cliente));
        when(productoRepository.findByIdForUpdate(11L)).thenReturn(Optional.of(prod));

        BoletaCreateRequest request = new BoletaCreateRequest(
                List.of(new BoletaItemRequest(11L, 3)),
                new DatosEntregaDTO("Calle 1", "RM", "Santiago", "Santiago", null, null)
        );

        assertThrows(BusinessException.class, () -> boletaService.crearBoleta("carlos.mendoza@gmail.com", request));
        assertEquals(1, prod.getStock(), "El intento rechazado no debe modificar el stock.");
        verify(productoRepository, never()).save(any(Producto.class));
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void debeRestituirStockAlDevolverBoleta() {
        Producto prod = new Producto();
        prod.setId(5L);
        prod.setStock(8);

        Boleta boleta = new Boleta();
        boleta.setId(100L);
        boleta.setNumBoleta(123456L);
        boleta.setFechaEmision(LocalDateTime.now());
        boleta.setEstado(EstadoBoleta.EMITIDA);
        boleta.setClienteNombre("Carlos");
        boleta.setClienteEmail("carlos.mendoza@gmail.com");
        boleta.setClienteRut("18.765.432-1");
        boleta.setMontoNeto(33613);
        boleta.setMontoIva(6387);
        boleta.setTotal(40000);

        cl.gamerzone.backend.model.DetalleBoleta det = new cl.gamerzone.backend.model.DetalleBoleta();
        det.setProducto(prod);
        det.setCodigoProducto("GZ-0005");
        det.setTituloProducto("Elden Ring");
        det.setCantidad(2);
        det.setPrecioUnitario(20000);
        det.setSubtotal(40000);
        boleta.agregarDetalle(det);

        when(boletaRepository.findById(100L)).thenReturn(Optional.of(boleta));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaDTO devuelta = boletaService.devolverBoleta(100L);

        assertEquals(10, prod.getStock());
        assertEquals("Devuelta", devuelta.estado());
        assertNotNull(devuelta.fechaDevolucion());

        assertThrows(BusinessException.class, () -> boletaService.devolverBoleta(100L));
        assertEquals(10, prod.getStock(), "Una boleta devuelta no debe restituir stock por segunda vez.");
        verify(productoRepository, times(1)).save(prod);
    }
}
