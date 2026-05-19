package cl.duoc.pagos.controller;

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

import cl.duoc.pagos.dto.PagoDTO;
import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;
import cl.duoc.pagos.service.PagoService;

@RestController
@RequestMapping("/api/v1/pagos")
public class PagoController {

    @Autowired
    private PagoService pagoService;

    //Todos los pagos
    @GetMapping
    public ResponseEntity<List<PagoDTO>> obtenerTodos() {
        List<PagoDTO> dtos = pagoService.obtenerTodos()
            .stream()
            .map(pagoService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Pago por ID
   @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> obtenerPorId(@PathVariable Integer id) {
         return pagoService.obtenerPorId(id)
            .map(pagoService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }   

    //Pago de una orden
   @GetMapping("/orden/{idOrden}")
    public ResponseEntity<PagoDTO> obtenerPorOrden(@PathVariable Integer idOrden) {
         return pagoService.obtenerPorOrden(idOrden)
            .map(pagoService::convertirADTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    //Pagos por estado
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoDTO>> obtenerPorEstado(@PathVariable EstadoPago estado) {
        List<PagoDTO> dtos = pagoService.obtenerPorEstado(estado)
            .stream()
            .map(pagoService::convertirADTO)
            .toList();
         return ResponseEntity.ok(dtos);
    }

    //Pagos por metodo
    @GetMapping("/metodo/{metodoPago}")
    public ResponseEntity<List<PagoDTO>> obtenerPorMetodoPago(@PathVariable MetodoPago metodoPago) {
        List<PagoDTO> dtos = pagoService.obtenerPorMetodoPago(metodoPago)
            .stream()
            .map(pagoService::convertirADTO)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    //Crear pago
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Pago pago) {
        try {
            Pago nuevo = pagoService.crear(pago);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Completar pago
    @PatchMapping("/{id}/completar")
    public ResponseEntity<?> completar(@PathVariable Integer id) {
        try {
            Pago pago = pagoService.completar(id);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //Rechazar pago
    @PatchMapping("/{id}/rechazar")
    public ResponseEntity<?> rechazar(@PathVariable Integer id) {
        try {
            Pago pago = pagoService.rechazar(id);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}