package cl.duoc.taller.dto;

import java.time.LocalDate;

import cl.duoc.taller.model.EstadoTaller;
import cl.duoc.taller.model.TipoServicio;
import lombok.Data;

@Data
public class TallerDTO {

    private Integer id;
    private Integer idUsuario;
    private TipoServicio tipoServicio;
    private EstadoTaller estado;
    private String descripcion;
    private LocalDate fechaReserva;
}