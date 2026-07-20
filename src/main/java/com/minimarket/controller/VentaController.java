package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Venta;
import com.minimarket.service.DetalleVentaService;
import com.minimarket.service.VentaService;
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
 * Controlador REST para el registro y consulta de ventas de MiniMarket Plus.
 */
@Tag(name = "Ventas", description = "Registro y consulta de ventas")
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Autowired
    private DetalleVentaService detalleVentaService;

    @Operation(summary = "Listar todas las ventas",
            description = "Obtiene la coleccion completa de ventas registradas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Venta.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<Venta>> listarVentas() {
        List<EntityModel<Venta>> ventas = ventaService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(ventas,
                linkTo(methodOn(VentaController.class).listarVentas()).withSelfRel());
    }

    @Operation(summary = "Obtener una venta por ID",
            description = "Retorna una venta especifica junto con enlaces a su usuario, su sucursal y su detalle.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "Identificador de la venta") @PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        return (venta != null) ? ResponseEntity.ok(toModel(venta)) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar una venta",
            description = "Registra una nueva venta en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Venta registrada correctamente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> guardarVenta(@RequestBody Venta venta) {
        Venta nueva = ventaService.save(venta);
        return ResponseEntity
                .created(linkTo(methodOn(VentaController.class).obtenerVentaPorId(nueva.getId())).toUri())
                .body(toModel(nueva));
    }

    @Operation(summary = "Detalle de una venta",
            description = "Obtiene las lineas de detalle (productos, cantidades y precios) asociadas a una venta.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle obtenido correctamente"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content)
    })
    @GetMapping("/{id}/detalles")
    public ResponseEntity<CollectionModel<EntityModel<DetalleVenta>>> detalleDeVenta(
            @Parameter(description = "Identificador de la venta") @PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        if (venta == null) {
            return ResponseEntity.notFound().build();
        }

        List<EntityModel<DetalleVenta>> detalles = detalleVentaService.findByVentaId(id).stream()
                .map(detalle -> EntityModel.of(detalle,
                        linkTo(methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(detalle.getId())).withSelfRel(),
                        linkTo(methodOn(VentaController.class).obtenerVentaPorId(id)).withRel("venta")))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<DetalleVenta>> recurso = CollectionModel.of(detalles,
                linkTo(methodOn(VentaController.class).detalleDeVenta(id)).withSelfRel(),
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(id)).withRel("venta"));

        return ResponseEntity.ok(recurso);
    }

    /**
     * Ensambla el EntityModel de Venta con enlaces self, coleccion, usuario, sucursal y detalle.
     */
    private EntityModel<Venta> toModel(Venta venta) {
        EntityModel<Venta> recurso = EntityModel.of(venta,
                linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).listarVentas()).withRel("lista-ventas"),
                linkTo(methodOn(VentaController.class).detalleDeVenta(venta.getId())).withRel("detalles"));

        if (venta.getUsuario() != null) {
            recurso.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(venta.getUsuario().getId())).withRel("usuario"));
        }

        if (venta.getSucursal() != null) {
            recurso.add(linkTo(methodOn(SucursalController.class)
                    .buscarPorId(venta.getSucursal().getId())).withRel("sucursal"));
        }

        return recurso;
    }
}