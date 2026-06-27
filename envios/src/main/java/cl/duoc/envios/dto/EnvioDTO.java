package cl.duoc.envios.dto;

import cl.duoc.envios.model.EstadoEnvio;
import lombok.Data;

@Data
public class EnvioDTO {

    private Integer id;
    private Integer idOrden;
    private Integer idUsuario;
    private EstadoEnvio estado;
}