package cl.duoc.notificaciones.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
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

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

    @Autowired
    private NotificacionService notificacionService;

    //Todas las notificaciones
    @GetMapping
    public ResponseEntity<List<NotificacionDTO>> obtenerTodas() {
        List<NotificacionDTO> dtos = notificacionService.obtenerTodas()
            .stream()
            .map(notificacionService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Notificaciones por ID
    @GetMapping("/{id}")
    public ResponseEntity<NotificacionDTO> obtenerPorId(@PathVariable Integer id) {
        return notificacionService.obtenerPorId(id)
            .map(notificacionService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //Notificaciones de un usuario
   @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorUsuario(idUsuario)
            .stream()
            .map(notificacionService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //No leidas de un usuario
   @GetMapping("/usuario/{idUsuario}/no-leidas")
    public ResponseEntity<List<NotificacionDTO>> obtenerNoLeidas(@PathVariable Integer idUsuario) {
        List<NotificacionDTO> dtos = notificacionService.obtenerNoLeidasPorUsuario(idUsuario)
            .stream()
            .map(notificacionService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Por tipo
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorTipo(@PathVariable TipoNotificacion tipo) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorTipo(tipo)
            .stream()
            .map(notificacionService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Por usuario y tipo
    @GetMapping("/usuario/{idUsuario}/tipo/{tipo}")
    public ResponseEntity<List<NotificacionDTO>> obtenerPorUsuarioYTipo(
            @PathVariable Integer idUsuario,
            @PathVariable TipoNotificacion tipo) {
        List<NotificacionDTO> dtos = notificacionService.obtenerPorUsuarioYTipo(idUsuario, tipo)
            .stream()
            .map(notificacionService::convertirADTO)
            .toList();
    return ResponseEntity.ok(dtos);
    }

    //Crear notificacion
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Notificacion notificacion) {
        try {
            Notificacion nueva = notificacionService.crear(notificacion);
            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Marcar como leida
    @PatchMapping("/{id}/leer")
    public ResponseEntity<?> marcarLeida(@PathVariable Integer id) {
        try {
            Notificacion notificacion = notificacionService.marcarLeida(id);
            return ResponseEntity.ok(notificacion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    //Marcar todas como leidas
    @PatchMapping("/usuario/{idUsuario}/leer-todas")
    public ResponseEntity<?> marcarTodasLeidas(@PathVariable Integer idUsuario) {
        try {
            notificacionService.marcarTodasLeidas(idUsuario);
            return ResponseEntity.ok("Todas las notificaciones marcadas como leidas");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    //Mostrar solo los valores validos
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleEnumError(org.springframework.http.converter.HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(
            "Tipo inválido. Los valores permitidos son: ORDEN, PAGO, ENVIO, TALLER, SISTEMA"
        );
    }
}