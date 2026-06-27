package cl.duoc.notificaciones.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.notificaciones.dto.NotificacionDTO;
import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;
import cl.duoc.notificaciones.repository.NotificacionRepository;

@Service
public class NotificacionService {

    @Autowired
    private NotificacionRepository notificacionRepository;

    //Obtener todas
    public List<Notificacion> obtenerTodas() {
        return notificacionRepository.findAll();
    }

    //Obtener por ID
    public Optional<Notificacion> obtenerPorId(Integer id) {
        return notificacionRepository.findById(id);
    }

    //Obtener por usuario
    public List<Notificacion> obtenerPorUsuario(Integer idUsuario) {
        return notificacionRepository.findByIdUsuario(idUsuario);
    }

    //Obtener no leidas por usuario
    public List<Notificacion> obtenerNoLeidasPorUsuario(Integer idUsuario) {
        return notificacionRepository.findByIdUsuarioAndLeidaFalse(idUsuario);
    }

    //Obtener por tipo
    public List<Notificacion> obtenerPorTipo(TipoNotificacion tipo) {
        return notificacionRepository.findByTipo(tipo);
    }

    //Obtener por usuario y tipo
    public List<Notificacion> obtenerPorUsuarioYTipo(Integer idUsuario, TipoNotificacion tipo) {
        return notificacionRepository.findByIdUsuarioAndTipo(idUsuario, tipo);
    }

    //Crear notificacion
    public Notificacion crear(Notificacion notificacion) {
        notificacion.setLeida(false);
        return notificacionRepository.save(notificacion);
    }

    //Marcar como leida
    public Notificacion marcarLeida(Integer id) {
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notificacion no encontrada con ID: " + id));
        notificacion.setLeida(true);
        return notificacionRepository.save(notificacion);
    }

    //Marcar todas como leidas
    public void marcarTodasLeidas(Integer idUsuario) {
        List<Notificacion> noLeidas = notificacionRepository.findByIdUsuarioAndLeidaFalse(idUsuario);
        noLeidas.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(noLeidas);
    }

    //DTO
    public NotificacionDTO convertirADTO(Notificacion notificacion) {
        NotificacionDTO dto = new NotificacionDTO();
            dto.setId(notificacion.getId());
            dto.setIdUsuario(notificacion.getIdUsuario());
            dto.setTipo(notificacion.getTipo());
            dto.setMensaje(notificacion.getMensaje());
            dto.setLeida(notificacion.getLeida());
        return dto;
    }

}