package cl.duoc.pagos.dto;

import java.math.BigDecimal;

import cl.duoc.pagos.model.EstadoPago;
import lombok.Data;

@Data
public class PagoDTO {

    private Integer id;
    private Integer idOrden;
    private EstadoPago estado;
    private BigDecimal monto;
}