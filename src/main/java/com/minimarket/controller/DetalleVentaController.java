package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Controlador REST para las lineas de detalle de una venta
 * (producto, cantidad y precio vendido).
 */
@Tag(name = "Detalle de Ventas", description = "Lineas de detalle asociadas a una venta")
@RestController
@RequestMapping("/api/detalle-ventas")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    @Operation(summary = "Listar todos los detalles de venta",
            description = "Obtiene la coleccion completa de lineas de detalle registradas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DetalleVenta.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<DetalleVenta>> listarDetalleVentas() {
        List<EntityModel<DetalleVenta>> detalles = detalleVentaService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(detalles,
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas()).withSelfRel());
    }

    @Operation(summary = "Obtener un detalle de venta por ID",
            description = "Retorna una linea de detalle especifica junto con enlaces a su venta y producto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle encontrado"),
            @ApiResponse(responseCode = "404", description = "Detalle no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<DetalleVenta>> obtenerDetalleVentaPorId(
            @Parameter(description = "Identificador del detalle de venta") @PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        return (detalleVenta != null) ? ResponseEntity.ok(toModel(detalleVenta)) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar un detalle de venta",
            description = "Crea una nueva linea de detalle asociada a una venta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Detalle registrado correctamente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<DetalleVenta>> guardarDetalleVenta(@RequestBody DetalleVenta detalleVenta) {
        DetalleVenta nuevo = detalleVentaService.save(detalleVenta);
        return ResponseEntity
                .created(linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(nuevo.getId())).toUri())
                .body(toModel(nuevo));
    }

    @Operation(summary = "Actualizar un detalle de venta",
            description = "Actualiza los datos de una linea de detalle ya registrada.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Detalle no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<DetalleVenta>> actualizarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta") @PathVariable Long id,
            @RequestBody DetalleVenta detalleVenta) {
        DetalleVenta existente = detalleVentaService.findById(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }
        detalleVenta.setId(id);
        return ResponseEntity.ok(toModel(detalleVentaService.save(detalleVenta)));
    }

    @Operation(summary = "Eliminar un detalle de venta",
            description = "Elimina una linea de detalle segun su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Detalle eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Detalle no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalleVenta(
            @Parameter(description = "Identificador del detalle de venta") @PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta != null) {
            detalleVentaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Ensambla el EntityModel de DetalleVenta con enlaces self, coleccion,
     * venta y producto asociados.
     */
    private EntityModel<DetalleVenta> toModel(DetalleVenta detalleVenta) {
        EntityModel<DetalleVenta> recurso = EntityModel.of(detalleVenta,
                linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(detalleVenta.getId())).withSelfRel(),
                linkTo(methodOn(DetalleVentaController.class).listarDetalleVentas()).withRel("lista-detalle-ventas"));

        if (detalleVenta.getVenta() != null) {
            recurso.add(linkTo(methodOn(VentaController.class)
                    .obtenerVentaPorId(detalleVenta.getVenta().getId())).withRel("venta"));
        }
        if (detalleVenta.getProducto() != null) {
            recurso.add(linkTo(methodOn(ProductoController.class)
                    .obtenerProductoPorId(detalleVenta.getProducto().getId())).withRel("producto"));
        }

        return recurso;
    }
}
