package cl.duoc.envios.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.envios.dto.EnvioDTO;
import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;
import cl.duoc.envios.service.EnvioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/envios")
@Tag(name = "Envios", description = "API para gestión de envíos")
public class EnvioController {

    @Autowired
    private EnvioService envioService;

    @Operation(summary = "Obtener todos los envíos", description = "Retorna lista de todos los envíos")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping
    public ResponseEntity<List<EnvioDTO>> obtenerTodos() {
        List<EnvioDTO> dtos = envioService.obtenerTodos().stream().map(envioService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener envío por ID", description = "Retorna un envío según su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Envío encontrado"),
        @ApiResponse(responseCode = "404", description = "Envío no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EnvioDTO> obtenerPorId(@PathVariable Integer id) {
        return envioService.obtenerPorId(id).map(envioService::convertirADTO).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener envío por orden", description = "Retorna el envío asociado a una orden")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Envío encontrado"),
        @ApiResponse(responseCode = "404", description = "Envío no encontrado")
    })
    @GetMapping("/orden/{idOrden}")
    public ResponseEntity<EnvioDTO> obtenerPorOrden(@PathVariable Integer idOrden) {
        return envioService.obtenerPorOrden(idOrden).map(envioService::convertirADTO).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener envíos por usuario", description = "Retorna lista de envíos de un usuario")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
        List<EnvioDTO> dtos = envioService.obtenerPorUsuario(idUsuario).stream().map(envioService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener envíos por estado", description = "Retorna lista de envíos según su estado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorEstado(@PathVariable EstadoEnvio estado) {
        List<EnvioDTO> dtos = envioService.obtenerPorEstado(estado).stream().map(envioService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener envíos por usuario y estado", description = "Retorna envíos filtrados por usuario y estado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/usuario/{idUsuario}/estado/{estado}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorUsuarioYEstado(@PathVariable Integer idUsuario, @PathVariable EstadoEnvio estado) {
        List<EnvioDTO> dtos = envioService.obtenerPorUsuarioYEstado(idUsuario, estado).stream().map(envioService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Crear envío", description = "Crea un nuevo envío para una orden confirmada")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Envío creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Orden ya tiene envío o no está confirmada")
    })
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Envio envio) {
        try {
            Envio nuevo = envioService.crear(envio);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Cambiar estado del envío", description = "Actualiza el estado de un envío")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
        @ApiResponse(responseCode = "400", description = "No se puede cambiar el estado")
    })
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody EstadoEnvio estado) {
        try {
            Envio envio = envioService.cambiarEstado(id, estado);
            return ResponseEntity.ok(envio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Cancelar envío", description = "Cancela un envío que no ha sido entregado")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Envío cancelado correctamente"),
        @ApiResponse(responseCode = "400", description = "No se puede cancelar el envío")
    })
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Integer id) {
        try {
            Envio envio = envioService.cancelar(id);
            return ResponseEntity.ok(envio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}