package com.minimarket;

import com.minimarket.entity.Sucursal;
import com.minimarket.repository.SucursalRepository;
import com.minimarket.service.impl.SucursalServiceImpl;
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
public class SucursalServiceImplTest {

    @Mock
    private SucursalRepository sucursalRepository;

    @InjectMocks
    private SucursalServiceImpl sucursalService;

    private Sucursal sucursal;

    @BeforeEach
    public void setUp() {
        // Sucursal de prueba reutilizada en varios tests
        sucursal = new Sucursal("MiniMarket Plus Providencia", "Av. Providencia 1234", "Providencia");
        sucursal.setId(1L);
    }

    @Test
    public void testListarTodas() {
        // Simula que el repository devuelve una lista con una sucursal
        when(sucursalRepository.findAll()).thenReturn(List.of(sucursal));

        List<Sucursal> resultado = sucursalService.listarTodas();

        assertEquals(1, resultado.size());
        assertEquals("MiniMarket Plus Providencia", resultado.get(0).getNombre());
        verify(sucursalRepository, times(1)).findAll();
    }

    @Test
    public void testBuscarPorIdExistente() {
        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));

        Sucursal resultado = sucursalService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals("Providencia", resultado.getComuna());
    }

    @Test
    public void testBuscarPorIdInexistenteLanzaExcepcion() {
        when(sucursalRepository.findById(99L)).thenReturn(Optional.empty());

        // Si la sucursal no existe, el servicio debe lanzar una excepcion
        assertThrows(RuntimeException.class, () -> sucursalService.buscarPorId(99L));
    }

    @Test
    public void testGuardar() {
        when(sucursalRepository.save(sucursal)).thenReturn(sucursal);

        Sucursal resultado = sucursalService.guardar(sucursal);

        assertNotNull(resultado);
        assertEquals("MiniMarket Plus Providencia", resultado.getNombre());
        verify(sucursalRepository, times(1)).save(sucursal);
    }

    @Test
    public void testActualizar() {
        Sucursal datosNuevos = new Sucursal("MiniMarket Plus Nunoa", "Av. Irarrazaval 5678", "Nunoa");

        when(sucursalRepository.findById(1L)).thenReturn(Optional.of(sucursal));
        when(sucursalRepository.save(any(Sucursal.class))).thenReturn(sucursal);

        Sucursal resultado = sucursalService.actualizar(1L, datosNuevos);

        assertEquals("MiniMarket Plus Nunoa", resultado.getNombre());
        assertEquals("Nunoa", resultado.getComuna());
    }

    @Test
    public void testEliminar() {
        sucursalService.eliminar(1L);

        // Verifica que el repository recibio la orden de eliminar ese id
        verify(sucursalRepository, times(1)).deleteById(1L);
    }
}
