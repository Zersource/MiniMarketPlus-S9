package com.minimarket;

import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto productoConStockBajo;

    @BeforeEach
    public void setUp() {
        // Producto con stock por debajo de su stock minimo
        productoConStockBajo = new Producto();
        productoConStockBajo.setId(4L);
        productoConStockBajo.setNombre("Leche Entera 1L");
        productoConStockBajo.setPrecio(1200.0);
        productoConStockBajo.setStock(2);
        productoConStockBajo.setStockMinimo(5);
    }

    @Test
    public void testFindStockCriticoDevuelveProductosBajoElMinimo() {
        when(productoRepository.findStockCritico()).thenReturn(List.of(productoConStockBajo));

        List<Producto> resultado = productoService.findStockCritico();

        assertEquals(1, resultado.size());
        assertEquals("Leche Entera 1L", resultado.get(0).getNombre());
        assertTrue(resultado.get(0).getStock() <= resultado.get(0).getStockMinimo());
        verify(productoRepository, times(1)).findStockCritico();
    }

    @Test
    public void testFindStockCriticoSinProductosCriticos() {
        // Cuando ningun producto esta bajo su stock minimo, la lista debe venir vacia
        when(productoRepository.findStockCritico()).thenReturn(List.of());

        List<Producto> resultado = productoService.findStockCritico();

        assertTrue(resultado.isEmpty());
    }

    @Test
    public void testFindByIdExistente() {
        when(productoRepository.findById(4L)).thenReturn(Optional.of(productoConStockBajo));

        Producto resultado = productoService.findById(4L);

        assertNotNull(resultado);
        assertEquals(2, resultado.getStock());
    }
}
