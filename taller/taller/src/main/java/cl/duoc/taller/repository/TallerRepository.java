package cl.duoc.taller.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cl.duoc.taller.model.EstadoTaller;
import cl.duoc.taller.model.Taller;
import cl.duoc.taller.model.TipoServicio;

@Repository
public interface TallerRepository extends JpaRepository<Taller, Integer> {

    //Buscar por usuario
    List<Taller> findByIdUsuario(Integer idUsuario);

    //Buscar por estado
    List<Taller> findByEstado(EstadoTaller estado);

    //BBuscar por tipo de servicio
    List<Taller> findByTipoServicio(TipoServicio tipoServicio);

    //Buscar por usuario y estado
    List<Taller> findByIdUsuarioAndEstado(Integer idUsuario, EstadoTaller estado);
}
