package com.minimarket.controller;

import com.minimarket.dto.RotacionProductoDTO;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST para reportes de gestion de MiniMarket Plus.
 * No expone recursos persistidos individuales, sino datos agregados,
 * por lo que no incorpora enlaces HATEOAS (no aplica a este tipo de endpoint).
 */
@Tag(name = "Reportes", description = "Reportes de gestion del minimarket")
@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    @Operation(summary = "Rotacion de productos",
            description = "Obtiene el listado de productos ordenados por cantidad total vendida, de mayor a menor, para identificar los mas y menos vendidos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reporte generado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RotacionProductoDTO.class)))
    })
    @GetMapping("/rotacion-productos")
    public ResponseEntity<List<RotacionProductoDTO>> rotacionProductos() {
        return ResponseEntity.ok(detalleVentaService.findRotacionProductos());
    }
}
