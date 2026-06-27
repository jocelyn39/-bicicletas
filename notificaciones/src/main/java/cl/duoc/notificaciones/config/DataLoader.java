package cl.duoc.notificaciones.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;
import cl.duoc.notificaciones.repository.NotificacionRepository;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private NotificacionRepository notificacionRepository;

    @Override
    public void run(String... args) throws Exception {
        if (notificacionRepository.count() == 0) {

            // Notificacion 1 - Orden creada
            Notificacion notif1 = new Notificacion();
            notif1.setIdUsuario(1);
            notif1.setTipo(TipoNotificacion.ORDEN);
            notif1.setMensaje("Tu orden ha sido creada exitosamente");
            notif1.setLeida(false);
            notificacionRepository.save(notif1);

            // Notificacion 2 - Pago confirmado
            Notificacion notif2 = new Notificacion();
            notif2.setIdUsuario(1);
            notif2.setTipo(TipoNotificacion.PAGO);
            notif2.setMensaje("Tu pago ha sido confirmado");
            notif2.setLeida(false);
            notificacionRepository.save(notif2);

            // Notificacion 3 - Envio despachado
            Notificacion notif3 = new Notificacion();
            notif3.setIdUsuario(1);
            notif3.setTipo(TipoNotificacion.ENVIO);
            notif3.setMensaje("Tu pedido ha sido despachado");
            notif3.setLeida(true);
            notificacionRepository.save(notif3);

            // Notificacion 4 - Taller
            Notificacion notif4 = new Notificacion();
            notif4.setIdUsuario(1);
            notif4.setTipo(TipoNotificacion.TALLER);
            notif4.setMensaje("Tu servicio de taller ha sido confirmado para el 20/05/2026");
            notif4.setLeida(false);
            notificacionRepository.save(notif4);

            // Notificacion 5 - Sistema
            Notificacion notif5 = new Notificacion();
            notif5.setIdUsuario(1);
            notif5.setTipo(TipoNotificacion.SISTEMA);
            notif5.setMensaje("Bienvenido a la tienda de bicicletas");
            notif5.setLeida(true);
            notificacionRepository.save(notif5);

            System.out.println("Datos de notificaciones cargados correctamente");
        } else {
            System.out.println("Ya existen datos en notificaciones, no se cargaron datos iniciales");
        }
    }
}
