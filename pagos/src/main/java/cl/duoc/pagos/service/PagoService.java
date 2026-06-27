package cl.duoc.pagos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.pagos.client.OrdenClient;
import cl.duoc.pagos.dto.PagoDTO;
import cl.duoc.pagos.model.EstadoOrden;
import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;
import cl.duoc.pagos.repository.PagoRepository;

@Service
public class PagoService {

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private OrdenClient ordenClient;

    //Obtener todos los pagos
    public List<Pago> obtenerTodos() {
        return pagoRepository.findAll();
    }

    //Obtener pago por ID
    public Optional<Pago> obtenerPorId(Integer id) {
        return pagoRepository.findById(id);
    }

    //Obtener pago por orden
    public Optional<Pago> obtenerPorOrden(Integer idOrden) {
        return pagoRepository.findByIdOrden(idOrden);
    }

    //Obtener pagos por estado
    public List<Pago> obtenerPorEstado(EstadoPago estado) {
        return pagoRepository.findByEstado(estado);
    }

    //Obtener pagos por metodo de pago
    public List<Pago> obtenerPorMetodoPago(MetodoPago metodoPago) {
        return pagoRepository.findByMetodoPago(metodoPago);
    }

    //Crear pago
    public Pago crear(Pago pago) {
        if (pagoRepository.existsByIdOrden(pago.getIdOrden())) {
            throw new RuntimeException("La orden " + pago.getIdOrden() + " ya tiene un pago registrado");
        }
        pago.setEstado(EstadoPago.PENDIENTE);
        return pagoRepository.save(pago);
    }

    //Completar pago
    public Pago completar(Integer id) {
        Pago pago = pagoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

         if (pago.getEstado() != EstadoPago.PENDIENTE) {
             throw new RuntimeException("Solo se pueden completar pagos en estado PENDIENTE");
        }

        pago.setEstado(EstadoPago.COMPLETADO);
        pagoRepository.save(pago);

        // Confirmar orden automáticamente
        ordenClient.cambiarEstado(pago.getIdOrden(), EstadoOrden.CONFIRMADA);

        return pago;
    }

    //Rechazar pago
    public Pago rechazar(Integer id) {
        Pago pago = pagoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pago no encontrado con ID: " + id));

          if (pago.getEstado() != EstadoPago.PENDIENTE) {
             throw new RuntimeException("Solo se pueden rechazar pagos en estado PENDIENTE");
        }

         pago.setEstado(EstadoPago.RECHAZADO);
         pagoRepository.save(pago);

        // Dejar orden en PENDIENTE
        ordenClient.cambiarEstado(pago.getIdOrden(), EstadoOrden.PENDIENTE);

        return pago;
    }

    //DTO
    public PagoDTO convertirADTO(Pago pago) {
        PagoDTO dto = new PagoDTO();
            dto.setId(pago.getId());
            dto.setIdOrden(pago.getIdOrden());
            dto.setEstado(pago.getEstado());
            dto.setMonto(pago.getMonto());
        return dto;
    }
}