package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.service.CategoriaService;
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
 * Controlador REST para la gestion de categorias de producto.
 */
@Tag(name = "Categorias", description = "Gestion de categorias de productos")
@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Listar todas las categorias",
            description = "Obtiene la coleccion completa de categorias registradas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Categoria.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<Categoria>> listarCategorias() {
        List<EntityModel<Categoria>> categorias = categoriaService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(categorias,
                linkTo(methodOn(CategoriaController.class).listarCategorias()).withSelfRel());
    }

    @Operation(summary = "Obtener una categoria por ID",
            description = "Retorna una categoria especifica junto con el enlace a sus productos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoria encontrada"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaPorId(
            @Parameter(description = "Identificador de la categoria") @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        return (categoria != null) ? ResponseEntity.ok(toModel(categoria)) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear una categoria",
            description = "Registra una nueva categoria de productos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Categoria creada correctamente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Categoria>> guardarCategoria(@RequestBody Categoria categoria) {
        Categoria nueva = categoriaService.save(categoria);
        return ResponseEntity
                .created(linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(nueva.getId())).toUri())
                .body(toModel(nueva));
    }

    @Operation(summary = "Actualizar una categoria",
            description = "Actualiza el nombre u otros datos de una categoria existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoria actualizada correctamente"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> actualizarCategoria(
            @Parameter(description = "Identificador de la categoria") @PathVariable Long id,
            @RequestBody Categoria categoria) {
        Categoria categoriaExistente = categoriaService.findById(id);
        if (categoriaExistente == null) {
            return ResponseEntity.notFound().build();
        }
        categoria.setId(id);
        return ResponseEntity.ok(toModel(categoriaService.save(categoria)));
    }

    @Operation(summary = "Eliminar una categoria",
            description = "Elimina una categoria segun su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoria eliminada correctamente"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @Parameter(description = "Identificador de la categoria") @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        if (categoria != null) {
            categoriaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Productos de una categoria",
            description = "Obtiene todos los productos que pertenecen a una categoria especifica.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Productos obtenidos correctamente"),
            @ApiResponse(responseCode = "404", description = "Categoria no encontrada", content = @Content)
    })
    @GetMapping("/{id}/productos")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> productosDeCategoria(
            @Parameter(description = "Identificador de la categoria") @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        if (categoria == null) {
            return ResponseEntity.notFound().build();
        }

        List<EntityModel<Producto>> productos = productoService.findByCategoriaId(id).stream()
                .map(producto -> EntityModel.of(producto,
                        linkTo(methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel(),
                        linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(id)).withRel("categoria")))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Producto>> recurso = CollectionModel.of(productos,
                linkTo(methodOn(CategoriaController.class).productosDeCategoria(id)).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(id)).withRel("categoria"));

        return ResponseEntity.ok(recurso);
    }

    /**
     * Ensambla el EntityModel de Categoria con enlaces self, coleccion y productos.
     */
    private EntityModel<Categoria> toModel(Categoria categoria) {
        return EntityModel.of(categoria,
                linkTo(methodOn(CategoriaController.class).obtenerCategoriaPorId(categoria.getId())).withSelfRel(),
                linkTo(methodOn(CategoriaController.class).listarCategorias()).withRel("lista-categorias"),
                linkTo(methodOn(CategoriaController.class).productosDeCategoria(categoria.getId())).withRel("productos"));
    }
}
