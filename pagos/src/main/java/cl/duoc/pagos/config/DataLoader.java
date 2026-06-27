package cl.duoc.pagos.config;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;
import cl.duoc.pagos.repository.PagoRepository;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private PagoRepository pagoRepository;

    @Override
    public void run(String... args) throws Exception {
        if (pagoRepository.count() == 0) {

            // Pago 1 - Orden 1 con efectivo
            Pago pago1 = new Pago();
            pago1.setIdOrden(1);
            pago1.setMetodoPago(MetodoPago.EFECTIVO);
            pago1.setEstado(EstadoPago.PENDIENTE);
            pago1.setMonto(new BigDecimal("850000.00"));
            pagoRepository.save(pago1);

            // Pago 2 - Orden 2 con tarjeta
            Pago pago2 = new Pago();
            pago2.setIdOrden(2);
            pago2.setMetodoPago(MetodoPago.TARJETA);
            pago2.setEstado(EstadoPago.COMPLETADO);
            pago2.setMonto(new BigDecimal("2150000.00"));
            pagoRepository.save(pago2);

            System.out.println("Datos de pagos cargados correctamente");
        } else {
            System.out.println("Ya existen datos en pagos, no se cargaron datos iniciales");
        }
    }
}
