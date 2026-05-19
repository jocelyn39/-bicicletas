package cl.duoc.taller.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.taller.client.NotificacionClient;
import cl.duoc.taller.dto.TallerDTO;
import cl.duoc.taller.model.EstadoTaller;
import cl.duoc.taller.model.Taller;
import cl.duoc.taller.model.TipoServicio;
import cl.duoc.taller.repository.TallerRepository;

@Service
public class TallerService {

    @Autowired
    private TallerRepository tallerRepository;

    @Autowired
    private NotificacionClient notificacionClient;

    //Obtener todos
    public List<Taller> obtenerTodos() {
        return tallerRepository.findAll();
    }

    //Obtener por ID
    public Optional<Taller> obtenerPorId(Integer id) {
        return tallerRepository.findById(id);
    }

    //Obtener por usuario
    public List<Taller> obtenerPorUsuario(Integer idUsuario) {
        return tallerRepository.findByIdUsuario(idUsuario);
    }

    //Obtener por estado
    public List<Taller> obtenerPorEstado(EstadoTaller estado) {
        return tallerRepository.findByEstado(estado);
    }

    //Obtener por tipo de servicio
    public List<Taller> obtenerPorTipoServicio(TipoServicio tipoServicio) {
        return tallerRepository.findByTipoServicio(tipoServicio);
    }

    //Obtener por usuario y estado
    public List<Taller> obtenerPorUsuarioYEstado(Integer idUsuario, EstadoTaller estado) {
        return tallerRepository.findByIdUsuarioAndEstado(idUsuario, estado);
    }

    //Crear servicio
    public Taller crear(Taller taller) {
        taller.setEstado(EstadoTaller.PENDIENTE);
        Taller guardado = tallerRepository.save(taller);

        //Notificar al usuario
        try {
            Map<String, Object> notificacion = new HashMap<>();
            notificacion.put("idUsuario", taller.getIdUsuario());
            notificacion.put("tipo", "TALLER");
            notificacion.put("mensaje", "Tu servicio de taller ha sido confirmado para el " + taller.getFechaReserva());
            notificacion.put("leida", false);
            notificacionClient.crear(notificacion);
        } catch (Exception e) {
            System.out.println("Error al enviar notificacion: " + e.getMessage());
        }

        return guardado;
    }

    //Cambiar estado
    public Taller cambiarEstado(Integer id, EstadoTaller nuevoEstado) {
        Taller taller = tallerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        if (taller.getEstado() == EstadoTaller.ENTREGADO) {
            throw new RuntimeException("No se puede cambiar el estado de un servicio ya entregado");
        }

         if (taller.getEstado() == EstadoTaller.CANCELADO) {
             throw new RuntimeException("No se puede cambiar el estado de un servicio cancelado");
        }

        taller.setEstado(nuevoEstado);
        Taller guardado = tallerRepository.save(taller);

        // Notificar cuando está LISTO
        if (nuevoEstado == EstadoTaller.LISTO) {
            try {
                Map<String, Object> notificacion = new HashMap<>();
                notificacion.put("idUsuario", taller.getIdUsuario());
                notificacion.put("tipo", "TALLER");
                notificacion.put("mensaje", "Tu bicicleta está lista para retirar");
                notificacion.put("leida", false);
                notificacionClient.crear(notificacion);
            } catch (Exception e) {
                System.out.println("Error al enviar notificacion: " + e.getMessage());
            }
        }

        return guardado;
    }

    //Cancelar servicio
    public Taller cancelar(Integer id) {
        Taller taller = tallerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado con ID: " + id));

        if (taller.getEstado() == EstadoTaller.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un servicio ya entregado");
        }

        taller.setEstado(EstadoTaller.CANCELADO);
        return tallerRepository.save(taller);
    }
    
    //DTO
    public TallerDTO convertirADTO(Taller taller) {
        TallerDTO dto = new TallerDTO();
            dto.setId(taller.getId());
            dto.setIdUsuario(taller.getIdUsuario());
            dto.setTipoServicio(taller.getTipoServicio());
            dto.setEstado(taller.getEstado());
            dto.setDescripcion(taller.getDescripcion());
            dto.setFechaReserva(taller.getFechaReserva());
        return dto;
    }
}