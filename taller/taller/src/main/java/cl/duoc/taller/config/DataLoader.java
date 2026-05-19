package cl.duoc.taller.config;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.taller.model.EstadoTaller;
import cl.duoc.taller.model.Taller;
import cl.duoc.taller.model.TipoServicio;
import cl.duoc.taller.repository.TallerRepository;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private TallerRepository tallerRepository;

    @Override
    public void run(String... args) throws Exception {
        if (tallerRepository.count() == 0) {

            // Servicio 1 - Reparacion cliente 1
            Taller taller1 = new Taller();
            taller1.setIdUsuario(1);
            taller1.setTipoServicio(TipoServicio.REPARACION);
            taller1.setEstado(EstadoTaller.PENDIENTE);
            taller1.setDescripcion("Cambio de frenos y ajuste de cambios");
            taller1.setFechaReserva(LocalDate.of(2026, 5, 20));
            tallerRepository.save(taller1);

            // Servicio 2 - Mantencion cliente 2
            Taller taller2 = new Taller();
            taller2.setIdUsuario(2);
            taller2.setTipoServicio(TipoServicio.MANTENCION);
            taller2.setEstado(EstadoTaller.EN_PROCESO);
            taller2.setDescripcion("Mantención preventiva completa");
            taller2.setFechaReserva(LocalDate.of(2026, 5, 21));
            tallerRepository.save(taller2);

            System.out.println("Datos de taller cargados correctamente");
        } else {
            System.out.println("Ya existen datos en taller, no se cargaron datos iniciales");
        }
    }
}