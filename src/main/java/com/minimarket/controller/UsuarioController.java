package com.minimarket.controller;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.service.CarritoService;
import com.minimarket.service.UsuarioService;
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
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Controlador REST para la administracion de usuarios y sus roles.
 * Expone ademas subrecursos anidados (carrito y ventas del usuario) para
 * ilustrar la navegacion HATEOAS entre entidades relacionadas.
 */
@Tag(name = "Usuarios", description = "Administracion de clientes y roles")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CarritoService carritoService;

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Listar todos los usuarios",
            description = "Obtiene la coleccion completa de usuarios registrados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Usuario.class)))
    })
    @GetMapping
    public CollectionModel<EntityModel<Usuario>> listarUsuarios() {
        List<EntityModel<Usuario>> usuarios = usuarioService.findAll().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(usuarios,
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withSelfRel());
    }

    @Operation(summary = "Obtener un usuario por ID",
            description = "Retorna un usuario especifico junto con enlaces a su carrito y su historial de ventas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(
            @Parameter(description = "Identificador del usuario") @PathVariable Long id) {
        Optional<Usuario> usuario = usuarioService.findById(id);
        return usuario.map(u -> ResponseEntity.ok(toModel(u)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Crear un nuevo usuario",
            description = "Registra un nuevo usuario en el sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado correctamente")
    })
    @PostMapping
    public ResponseEntity<EntityModel<Usuario>> guardarUsuario(@RequestBody Usuario usuario) {
        Usuario nuevo = usuarioService.save(usuario);
        return ResponseEntity
                .created(linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(nuevo.getId())).toUri())
                .body(toModel(nuevo));
    }

    @Operation(summary = "Actualizar un usuario existente",
            description = "Actualiza los datos de un usuario ya registrado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @Parameter(description = "Identificador del usuario") @PathVariable Long id,
            @RequestBody Usuario usuario) {
        Optional<Usuario> usuarioExistente = usuarioService.findById(id);
        if (usuarioExistente.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        usuario.setId(id);
        return ResponseEntity.ok(toModel(usuarioService.save(usuario)));
    }

    @Operation(summary = "Eliminar un usuario",
            description = "Elimina un usuario del sistema segun su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "Identificador del usuario") @PathVariable Long id) {
        Optional<Usuario> usuario = usuarioService.findById(id);
        if (usuario.isPresent()) {
            usuarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Carrito de compras de un usuario",
            description = "Obtiene los items del carrito de compras que pertenecen a un usuario especifico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Carrito obtenido correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/{id}/carrito")
    public ResponseEntity<CollectionModel<EntityModel<Carrito>>> carritoDelUsuario(
            @Parameter(description = "Identificador del usuario") @PathVariable Long id) {
        if (usuarioService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<EntityModel<Carrito>> items = carritoService.findByUsuarioId(id).stream()
                .map(item -> EntityModel.of(item,
                        linkTo(methodOn(CarritoController.class).obtenerCarritoPorId(item.getId())).withSelfRel(),
                        linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withRel("usuario")))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Carrito>> recurso = CollectionModel.of(items,
                linkTo(methodOn(UsuarioController.class).carritoDelUsuario(id)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withRel("usuario"));

        return ResponseEntity.ok(recurso);
    }

    @Operation(summary = "Historial de ventas de un usuario",
            description = "Obtiene las ventas realizadas por un usuario especifico.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ventas obtenidas correctamente"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content)
    })
    @GetMapping("/{id}/ventas")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> ventasDelUsuario(
            @Parameter(description = "Identificador del usuario") @PathVariable Long id) {
        if (usuarioService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        List<EntityModel<Venta>> ventas = ventaService.findByUsuarioId(id).stream()
                .map(venta -> EntityModel.of(venta,
                        linkTo(methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel(),
                        linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withRel("usuario")))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Venta>> recurso = CollectionModel.of(ventas,
                linkTo(methodOn(UsuarioController.class).ventasDelUsuario(id)).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(id)).withRel("usuario"));

        return ResponseEntity.ok(recurso);
    }

    /**
     * Ensambla el EntityModel de Usuario con enlaces self, coleccion,
     * carrito propio y ventas propias.
     */
    private EntityModel<Usuario> toModel(Usuario usuario) {
        return EntityModel.of(usuario,
                linkTo(methodOn(UsuarioController.class).obtenerUsuarioPorId(usuario.getId())).withSelfRel(),
                linkTo(methodOn(UsuarioController.class).listarUsuarios()).withRel("lista-usuarios"),
                linkTo(methodOn(UsuarioController.class).carritoDelUsuario(usuario.getId())).withRel("carrito"),
                linkTo(methodOn(UsuarioController.class).ventasDelUsuario(usuario.getId())).withRel("ventas"));
    }
}
