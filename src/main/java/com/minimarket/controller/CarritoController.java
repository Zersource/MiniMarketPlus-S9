package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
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
 * Controlador REST para el carrito de compras de MiniMarket Plus.
 * Cada item del carrito enlaza (HATEOAS) al usuario y al producto asociados,
 * facilitando la navegacion sin necesidad de conocer las rutas de antemano.
 */
@Tag(name = "Carrito", description = "Operaciones para agregar y eliminar productos del carrito de compras")
@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Operation(summary = "Listar el carrito de compras",
            description = "Obtiene todos los items registrados en el carrito de compras.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Carrito.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<Carrito>> listarCarrito() {
        List<EntityModel<Carrito>> items = carritoService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(items,
                linkTo(methodOn(CarritoController.class).listarCarrito()).withSelfRel());
    }

    @Operation(summary = "Obtener un item del carrito por ID",
            description = "Retorna un item especifico del carrito con enlaces a su usuario y producto.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item encontrado"),
            @ApiResponse(responseCode = "404", description = "Item no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(
            @Parameter(description = "Identificador del item del carrito") @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        return (carrito != null) ? ResponseEntity.ok(toModel(carrito)) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar un producto al carrito",
            description = "Registra un nuevo item en el carrito de compras.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item agregado correctamente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Carrito>> agregarProductoAlCarrito(@RequestBody Carrito carrito) {
        Carrito nuevo = carritoService.save(carrito);
        return ResponseEntity
                .created(linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(nuevo.getId())).toUri())
                .body(toModel(nuevo));
    }

    @Operation(summary = "Actualizar un item del carrito",
            description = "Actualiza la cantidad u otros datos de un item existente en el carrito.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Item no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(
            @Parameter(description = "Identificador del item del carrito") @PathVariable Long id,
            @RequestBody Carrito carrito) {
        Carrito existente = carritoService.findById(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }
        carrito.setId(id);
        return ResponseEntity.ok(toModel(carritoService.save(carrito)));
    }

    @Operation(summary = "Eliminar un producto del carrito",
            description = "Elimina un item del carrito de compras segun su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Item no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(
            @Parameter(description = "Identificador del item del carrito") @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Ensambla el EntityModel de Carrito con enlaces self, lista-carrito,
     * usuario y producto asociados.
     */
    private EntityModel<Carrito> toModel(Carrito carrito) {
        EntityModel<Carrito> recurso = EntityModel.of(carrito,
                linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(carrito.getId())).withSelfRel(),
                linkTo(methodOn(CarritoController.class).listarCarrito()).withRel("lista-carrito"));

        if (carrito.getUsuario() != null) {
            recurso.add(linkTo(methodOn(UsuarioController.class)
                    .obtenerUsuarioPorId(carrito.getUsuario().getId())).withRel("usuario"));
        }
        if (carrito.getProducto() != null) {
            recurso.add(linkTo(methodOn(ProductoController.class)
                    .obtenerProductoPorId(carrito.getProducto().getId())).withRel("producto"));
        }

        return recurso;
    }
}
