package cl.duoc.notificaciones.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

    //Buscar por usuario
    List<Notificacion> findByIdUsuario(Integer idUsuario);

    //Buscar no leidas por usuario
    List<Notificacion> findByIdUsuarioAndLeidaFalse(Integer idUsuario);

    //Buscar por tipo
    List<Notificacion> findByTipo(TipoNotificacion tipo);

    //Buscar por usuario y tipo
    List<Notificacion> findByIdUsuarioAndTipo(Integer idUsuario, TipoNotificacion tipo);
}