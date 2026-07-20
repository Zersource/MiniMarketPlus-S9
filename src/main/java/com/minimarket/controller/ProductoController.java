package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.service.InventarioService;
import com.minimarket.service.ProductoService;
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
 * Controlador REST para la gestion de productos de MiniMarket Plus.
 * Documenta cada endpoint con OpenAPI (OAS) e incorpora enlaces HATEOAS
 * (EntityModel / CollectionModel) para facilitar la navegacion hacia
 * recursos relacionados: su categoria y sus movimientos de inventario.
 */
@Tag(name = "Productos", description = "Gestion completa de productos del minimarket")
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private InventarioService inventarioService;

    @Operation(summary = "Listar todos los productos",
            description = "Obtiene la coleccion completa de productos registrados, cada uno con sus enlaces HATEOAS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<EntityModel<Producto>> productos = productoService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarProductos()).withSelfRel());
    }

    @Operation(summary = "Obtener un producto por ID",
            description = "Retorna un producto especifico junto con enlaces a su categoria y sus movimientos de inventario.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto encontrado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador del producto") @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(toModel(producto));
    }

    @Operation(summary = "Crear un nuevo producto",
            description = "Registra un producto nuevo en el catalogo y retorna el recurso creado con sus enlaces.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Producto creado correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class)))
    })
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> guardarProducto(@RequestBody Producto producto) {
        Producto nuevo = productoService.save(producto);
        EntityModel<Producto> recurso = toModel(nuevo);
        return ResponseEntity
                .created(linkTo(methodOn(ProductoController.class).obtenerProductoPorId(nuevo.getId())).toUri())
                .body(recurso);
    }

    @Operation(summary = "Actualizar un producto existente",
            description = "Actualiza los datos de un producto ya registrado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @Parameter(description = "Identificador del producto") @PathVariable Long id,
            @RequestBody Producto producto) {
        Producto productoExistente = productoService.findById(id);
        if (productoExistente == null) {
            return ResponseEntity.notFound().build();
        }
        producto.setId(id);
        return ResponseEntity.ok(toModel(productoService.save(producto)));
    }

    @Operation(summary = "Eliminar un producto",
            description = "Elimina un producto del catalogo segun su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @Parameter(description = "Identificador del producto") @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            productoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Movimientos de inventario de un producto",
            description = "Obtiene el historial de movimientos de stock (entradas/salidas) asociados a un producto especifico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimientos obtenidos correctamente")
    })
    @GetMapping("/{id}/inventario")
    public ResponseEntity<CollectionModel<EntityModel<Inventario>>> movimientosDeInventario(
            @Parameter(description = "Identificador del producto") @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto == null) {
            return ResponseEntity.notFound().build();
        }

        List<EntityModel<Inventario>> movimientos = inventarioService.findByProductoId(id).stream()
                .map(mov -> EntityModel.of(mov,
                        linkTo(methodOn(InventarioController.class).obtenerMovimientoPorId(mov.getId())).withSelfRel(),
                        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withRel("producto")))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Inventario>> recurso = CollectionModel.of(movimientos,
                linkTo(methodOn(ProductoController.class).movimientosDeInventario(id)).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(id)).withRel("producto"));

        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Listar productos con stock critico",
            description = "Obtiene los productos cuyo stock actual es menor o igual a su stock minimo definido, para automatizar la reposicion.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class)))
    })
    @GetMapping("/stock-critico")
    public CollectionModel<EntityModel<Producto>> listarStockCritico() {
        List<EntityModel<Producto>> productos = productoService.findStockCritico().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoController.class).listarStockCritico()).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"));
    }

    /**
     * Ensambla el EntityModel de Producto agregando los enlaces HATEOAS:
     * self, coleccion de productos, categoria asociada e inventario del producto.
     */
    private EntityModel<Producto> toModel(Producto producto) {
        EntityModel<Producto> recurso = EntityModel.of(producto,
                linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).listarProductos()).withRel("lista-productos"),
                linkTo(methodOn(ProductoController.class).movimientosDeInventario(producto.getId())).withRel("inventario"));

        if (producto.getCategoria() != null) {
            recurso.add(linkTo(methodOn(CategoriaController.class)
                    .obtenerCategoriaPorId(producto.getCategoria().getId())).withRel("categoria"));
        }

        return recurso;
    }
}
