package cl.duoc.pagos.client;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import cl.duoc.pagos.model.EstadoOrden;

@FeignClient(name = "ordenes", url = "http://localhost:8804")
public interface OrdenClient {

    @PutMapping("/api/v1/ordenes/{id}/estado")
    void cambiarEstado(@PathVariable Integer id, @RequestBody EstadoOrden estado);
}