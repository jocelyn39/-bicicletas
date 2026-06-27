package cl.duoc.notificaciones.controller;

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

import cl.duoc.notificaciones.dto.NotificacionDTO;
import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;
import cl.duoc.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/notificaciones")
@Tag(name = "Notificaciones", description = "API para gestión de notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    @Operation(summary = "Obtener todas las notificaciones", description = "Retorna lista de todas las notificaciones")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping
    public ResponseEntity<List<NotificacionDTO>> obtenerTodas() {
        List<NotificacionDTO> dtos = notificacionService.obtenerTodas().stream().map(notificacionService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener notificación por ID", description = "Retorna una notificación según su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificación encontrada"),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> obtenerPorId(@PathVariable Integer id) {
        return notificacionService.obtenerPorId(id).map(notificacionService::convertirADTO).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener notificaciones por usuario", description = "Retorna notificaciones de un usuario")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorUsuario(idUsuario).stream().map(notificacionService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener notificaciones no leídas", description = "Retorna notificaciones no leídas de un usuario")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public ResponseEntity<List<NotificacionDTO>> obtenerNoLeidas(@PathVariable Integer idUsuario) {
        List<NotificacionDTO> dtos = notificacionService.obtenerNoLeidasPorUsuario(idUsuario).stream().map(notificacionService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener notificaciones por tipo", description = "Retorna notificaciones según su tipo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorTipo(@PathVariable TipoNotificacion tipo) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorTipo(tipo).stream().map(notificacionService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener notificaciones por usuario y tipo", description = "Retorna notificaciones filtradas por usuario y tipo")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/usuario/{idUsuario}/tipo/{tipo}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorUsuarioYTipo(@PathVariable Integer idUsuario, @PathVariable TipoNotificacion tipo) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorUsuarioYTipo(idUsuario, tipo).stream().map(notificacionService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Crear notificación", description = "Crea una nueva notificación para un usuario")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Notificación creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Notificacion notificacion) {
        try {
            Notificacion nueva = notificacionService.crear(notificacion);
            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Marcar notificación como leída", description = "Marca una notificación específica como leída")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificación marcada como leída"),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @PatchMapping("/{id}/leer")
    public ResponseEntity<?> marcarLeida(@PathVariable Integer id) {
        try {
            Notificacion notificacion = notificacionService.marcarLeida(id);
            return ResponseEntity.ok(notificacion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Marcar todas como leídas", description = "Marca todas las notificaciones de un usuario como leídas")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Todas marcadas como leídas"),
        @ApiResponse(responseCode = "400", description = "Error al procesar")
    })
    @PatchMapping("/usuario/{idUsuario}/leer-todas")
    public ResponseEntity<?> marcarTodasLeidas(@PathVariable Integer idUsuario) {
        try {
            notificacionService.marcarTodasLeidas(idUsuario);
            return ResponseEntity.ok("Todas las notificaciones marcadas como leidas");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleEnumError(org.springframework.http.converter.HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body("Tipo inválido. Los valores permitidos son: ORDEN, PAGO, ENVIO, TALLER, SISTEMA");
    }
} 