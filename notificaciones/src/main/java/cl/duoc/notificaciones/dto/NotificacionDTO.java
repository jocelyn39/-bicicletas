package cl.duoc.notificaciones.dto;

import cl.duoc.notificaciones.model.TipoNotificacion;
import lombok.Data;

@Data
public class NotificacionDTO {

    private Integer id;
    private Integer idUsuario;
    private TipoNotificacion tipo;
    private String mensaje;
    private Boolean leida;
}