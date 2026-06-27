package cl.duoc.envios.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;

@Repository
public interface EnvioRepository extends JpaRepository<Envio, Integer> {

    //Buscar envio por orden
    Optional<Envio> findByIdOrden(Integer idOrden);

    //Buscar envios por usuario
    List<Envio> findByIdUsuario(Integer idUsuario);

    //Buscar envios por estado
    List<Envio> findByEstado(EstadoEnvio estado);

    //Buscar envios por usuario y estado
    List<Envio> findByIdUsuarioAndEstado(Integer idUsuario, EstadoEnvio estado);

    //Verificar si una orden ya tiene envio
    boolean existsByIdOrden(Integer idOrden);
}