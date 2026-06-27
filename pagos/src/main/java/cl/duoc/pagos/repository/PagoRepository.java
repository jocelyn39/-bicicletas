package cl.duoc.pagos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    //Buscar pago por orden
    Optional<Pago> findByIdOrden(Integer idOrden);

    //Buscar pagos por estado
    List<Pago> findByEstado(EstadoPago estado);

    //Buscar pagos por método de pago
    List<Pago> findByMetodoPago(MetodoPago metodoPago);

    //Verificar si una orden ya tiene pago
    boolean existsByIdOrden(Integer idOrden);
}