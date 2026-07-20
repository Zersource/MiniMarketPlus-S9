package com.minimarket.repository;

import com.minimarket.dto.RotacionProductoDTO;
import com.minimarket.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {
    List<DetalleVenta> findByVentaId(Long ventaId);

    @Query("SELECT new com.minimarket.dto.RotacionProductoDTO(p.id, p.nombre, SUM(dv.cantidad)) " +
            "FROM DetalleVenta dv JOIN dv.producto p " +
            "GROUP BY p.id, p.nombre " +
            "ORDER BY SUM(dv.cantidad) DESC")
    List<RotacionProductoDTO> findRotacionProductos();
}
