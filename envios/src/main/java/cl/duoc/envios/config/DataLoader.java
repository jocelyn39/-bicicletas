package cl.duoc.envios.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;
import cl.duoc.envios.repository.EnvioRepository;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private EnvioRepository envioRepository;

    @Override
    public void run(String... args) throws Exception {
        if (envioRepository.count() == 0) {

            // Envio 1 - Orden 1
            Envio envio1 = new Envio();
            envio1.setIdOrden(1);
            envio1.setIdUsuario(1);
            envio1.setEstado(EstadoEnvio.PENDIENTE);
            envio1.setDireccion("Av. Providencia");
            envio1.setCiudad("Santiago");
            envio1.setRegion("Metropolitana");
            envioRepository.save(envio1);

            // Envio 2 - Orden 2
            Envio envio2 = new Envio();
            envio2.setIdOrden(2);
            envio2.setIdUsuario(1);
            envio2.setEstado(EstadoEnvio.DESPACHADO);
            envio2.setDireccion("Calle Las Condes");
            envio2.setCiudad("Santiago");
            envio2.setRegion("Metropolitana");
            envioRepository.save(envio2);

            System.out.println("Datos de envios cargados correctamente");
        } else {
            System.out.println("Ya existen datos en envios, no se cargaron datos iniciales");
        }
    }
}