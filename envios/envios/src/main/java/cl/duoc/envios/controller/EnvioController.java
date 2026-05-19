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

@RestController
@RequestMapping("/api/v1/envios")
public class EnvioController {

    @Autowired
    private EnvioService envioService;

    //Todos los envios
    @GetMapping
    public ResponseEntity<List<EnvioDTO>> obtenerTodos() {
        List<EnvioDTO> dtos = envioService.obtenerTodos()
            .stream()
            .map(envioService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Envio por ID
    @GetMapping("/{id}")
    public ResponseEntity<EnvioDTO> obtenerPorId(@PathVariable Integer id) {
        return envioService.obtenerPorId(id)
            .map(envioService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //Envio de una orden
    @GetMapping("/orden/{idOrden}")
    public ResponseEntity<EnvioDTO> obtenerPorOrden(@PathVariable Integer idOrden) {
         return envioService.obtenerPorOrden(idOrden)
            .map(envioService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //Envios de un usuario
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorUsuario(@PathVariable Integer idUsuario) {
        List<EnvioDTO> dtos = envioService.obtenerPorUsuario(idUsuario)
            .stream()
            .map(envioService::convertirADTO)
            .toList();
         return ResponseEntity.ok(dtos);
    }

    //Envios por estado
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorEstado(@PathVariable EstadoEnvio estado) {
         List<EnvioDTO> dtos = envioService.obtenerPorEstado(estado)
            .stream()
            .map(envioService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Envios de usuario por estado
    @GetMapping("/usuario/{idUsuario}/estado/{estado}")
    public ResponseEntity<List<EnvioDTO>> obtenerPorUsuarioYEstado(
        @PathVariable Integer idUsuario,
        @PathVariable EstadoEnvio estado) {
    List<EnvioDTO> dtos = envioService.obtenerPorUsuarioYEstado(idUsuario, estado)
            .stream()
            .map(envioService::convertirADTO)
            .toList();
    return ResponseEntity.ok(dtos);
    }

    //Crear envio
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Envio envio) {
        try {
            Envio nuevo = envioService.crear(envio);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Cambiar estado
    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(@PathVariable Integer id, @RequestBody EstadoEnvio estado) {
        try {
            Envio envio = envioService.cambiarEstado(id, estado);
            return ResponseEntity.ok(envio);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Cancelar envio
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