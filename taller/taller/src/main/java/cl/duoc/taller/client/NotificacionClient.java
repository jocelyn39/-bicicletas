package cl.duoc.taller.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notificaciones", url = "http://localhost:8808")
public interface NotificacionClient {

    @PostMapping("/api/v1/notificaciones")
    Map<String, Object> crear(@RequestBody Map<String, Object> notificacion);
}