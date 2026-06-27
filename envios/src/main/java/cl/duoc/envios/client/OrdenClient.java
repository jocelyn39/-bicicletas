package cl.duoc.envios.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ordenes", url = "http://localhost:8804")
public interface OrdenClient {

    @GetMapping("/api/v1/ordenes/{id}")
    Map<String, Object> obtenerPorId(@PathVariable Integer id);
}