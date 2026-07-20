package com.minimarket;

import com.minimarket.dto.RotacionProductoDTO;
import com.minimarket.repository.DetalleVentaRepository;
import com.minimarket.service.impl.DetalleVentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DetalleVentaServiceImplTest {

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @InjectMocks
    private DetalleVentaServiceImpl detalleVentaService;

    @Test
    public void testFindRotacionProductosOrdenaDeMayorAMenor() {
        // Simula el resultado ya agregado y ordenado que devolveria la consulta JPQL
        RotacionProductoDTO masVendido = new RotacionProductoDTO(1L, "Arroz 1kg", 10L);
        RotacionProductoDTO menosVendido = new RotacionProductoDTO(4L, "Leche Entera 1L", 3L);

        when(detalleVentaRepository.findRotacionProductos())
                .thenReturn(List.of(masVendido, menosVendido));

        List<RotacionProductoDTO> resultado = detalleVentaService.findRotacionProductos();

        assertEquals(2, resultado.size());
        assertEquals("Arroz 1kg", resultado.get(0).getNombreProducto());
        assertEquals(10L, resultado.get(0).getCantidadTotalVendida());
        assertTrue(resultado.get(0).getCantidadTotalVendida() >= resultado.get(1).getCantidadTotalVendida());
        verify(detalleVentaRepository, times(1)).findRotacionProductos();
    }

    @Test
    public void testFindRotacionProductosSinVentasDevuelveListaVacia() {
        when(detalleVentaRepository.findRotacionProductos()).thenReturn(List.of());

        List<RotacionProductoDTO> resultado = detalleVentaService.findRotacionProductos();

        assertTrue(resultado.isEmpty());
    }
}
