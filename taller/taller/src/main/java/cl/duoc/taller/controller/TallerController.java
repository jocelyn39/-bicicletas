package cl.duoc.taller.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.taller.dto.TallerDTO;
import cl.duoc.taller.model.EstadoTaller;
import cl.duoc.taller.model.Taller;
import cl.duoc.taller.model.TipoServicio;
import cl.duoc.taller.service.TallerService;

@RestController
@RequestMapping("/api/v1/taller")
public class TallerController {

    @Autowired
    private TallerService tallerService;

    //Todos los servicios
    @GetMapping
    public ResponseEntity<List<TallerDTO>> obtenerTodos() {
        List<TallerDTO> dtos = tallerService.obtenerTodos()
            .stream()
            .map(tallerService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Servicio por ID
    @GetMapping("/{id}")
    public ResponseEntity<TallerDTO> obtenerPorId(@PathVariable Integer id) {
        return tallerService.obtenerPorId(id)
            .map(tallerService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //Servicios de un usuario
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<TallerDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
         List<TallerDTO> dtos = tallerService.obtenerPorUsuario(idUsuario)
            .stream()
            .map(tallerService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Servicios por estado
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<TallerDTO>> obtenerPorEstado(@PathVariable EstadoTaller estado) {
        List<TallerDTO> dtos = tallerService.obtenerPorEstado(estado)
            .stream()
            .map(tallerService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Servicios por tipo
    @GetMapping("/tipo/{tipoServicio}")
    public ResponseEntity<List<TallerDTO>> obtenerPorTipoServicio(@PathVariable TipoServicio tipoServicio) {
        List<TallerDTO> dtos = tallerService.obtenerPorTipoServicio(tipoServicio)
            .stream()
            .map(tallerService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Servicios de usuario por estado
    @GetMapping("/usuario/{idUsuario}/estado/{estado}")
    public ResponseEntity<List<TallerDTO>> obtenerPorUsuarioYEstado(
        @PathVariable Integer idUsuario,
        @PathVariable EstadoTaller estado) {
    List<TallerDTO> dtos = tallerService.obtenerPorUsuarioYEstado(idUsuario, estado)
            .stream()
            .map(tallerService::convertirADTO)
            .toList();
    return ResponseEntity.ok(dtos);
}

    //Crear servicio
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Taller taller) {
        try {
            Taller nuevo = tallerService.crear(taller);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Cambiar estado
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody EstadoTaller estado) {
        try {
            Taller taller = tallerService.cambiarEstado(id, estado);
            return ResponseEntity.ok(taller);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

     @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleEnumError(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(
            "Estado inválido. Los valores permitidos son: PENDIENTE, EN_PROCESO, LISTO, ENTREGADO, CANCELADO"
        );
    }

    //Cancelar servicio
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelar(@PathVariable Integer id) {
        try {
            Taller taller = tallerService.cancelar(id);
            return ResponseEntity.ok(taller);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}