package cl.duoc.envios.client;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "usuarios", url = "http://localhost:8801")
public interface UsuarioClient {

    @GetMapping("/api/v1/usuarios/{id}")
    Map<String, Object> obtenerPorId(@PathVariable Integer id);
}