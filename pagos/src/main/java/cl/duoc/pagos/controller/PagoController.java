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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/pagos")
@Tag(name = "Pagos", description = "API para gestión de pagos")
public class PagoController {

    @Autowired
    private PagoService pagoService;

    @Operation(summary = "Obtener todos los pagos", description = "Retorna lista de todos los pagos")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping
    public ResponseEntity<List<PagoDTO>> obtenerTodos() {
        List<PagoDTO> dtos = pagoService.obtenerTodos().stream().map(pagoService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener pago por ID", description = "Retorna un pago según su ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago encontrado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PagoDTO> obtenerPorId(@PathVariable Integer id) {
        return pagoService.obtenerPorId(id).map(pagoService::convertirADTO).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener pago por orden", description = "Retorna el pago asociado a una orden")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago encontrado"),
        @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    })
    @GetMapping("/orden/{idOrden}")
    public ResponseEntity<PagoDTO> obtenerPorOrden(@PathVariable Integer idOrden) {
        return pagoService.obtenerPorOrden(idOrden).map(pagoService::convertirADTO).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener pagos por estado", description = "Retorna pagos según su estado")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoDTO>> obtenerPorEstado(@PathVariable EstadoPago estado) {
        List<PagoDTO> dtos = pagoService.obtenerPorEstado(estado).stream().map(pagoService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Obtener pagos por método", description = "Retorna pagos según el método de pago")
    @ApiResponses({ @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente") })
    @GetMapping("/metodo/{metodoPago}")
    public ResponseEntity<List<PagoDTO>> obtenerPorMetodoPago(@PathVariable MetodoPago metodoPago) {
        List<PagoDTO> dtos = pagoService.obtenerPorMetodoPago(metodoPago).stream().map(pagoService::convertirADTO).toList();
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Crear pago", description = "Crea un nuevo pago para una orden")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pago creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Orden ya tiene pago registrado")
    })
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Pago pago) {
        try {
            Pago nuevo = pagoService.crear(pago);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Completar pago", description = "Completa un pago pendiente y confirma la orden")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago completado correctamente"),
        @ApiResponse(responseCode = "400", description = "El pago no está en estado PENDIENTE")
    })
    @PatchMapping("/{id}/completar")
    public ResponseEntity<?> completar(@PathVariable Integer id) {
        try {
            Pago pago = pagoService.completar(id);
            return ResponseEntity.ok(pago);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Rechazar pago", description = "Rechaza un pago pendiente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pago rechazado correctamente"),
        @ApiResponse(responseCode = "400", description = "El pago no está en estado PENDIENTE")
    })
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