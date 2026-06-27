package cl.duoc.envios.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cl.duoc.envios.client.OrdenClient;
import cl.duoc.envios.client.UsuarioClient;
import cl.duoc.envios.dto.EnvioDTO;
import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;
import cl.duoc.envios.repository.EnvioRepository;

@Service
public class EnvioService {

    @Autowired
    private EnvioRepository envioRepository;

    @Autowired
    private OrdenClient ordenClient;

    @Autowired
    private UsuarioClient usuarioClient;

    //Obtener todos los envios
    public List<Envio> obtenerTodos() {
        return envioRepository.findAll();
    }

    //Obtener envio por ID
    public Optional<Envio> obtenerPorId(Integer id) {
        return envioRepository.findById(id);
    }

    //Obtener envio por orden
    public Optional<Envio> obtenerPorOrden(Integer idOrden) {
        return envioRepository.findByIdOrden(idOrden);
    }

    //Obtener envios por usuario
    public List<Envio> obtenerPorUsuario(Integer idUsuario) {
        return envioRepository.findByIdUsuario(idUsuario);
    }

    //Obtener envios por estado
    public List<Envio> obtenerPorEstado(EstadoEnvio estado) {
        return envioRepository.findByEstado(estado);
    }

    //Obtener envios por usuario y estado
    public List<Envio> obtenerPorUsuarioYEstado(Integer idUsuario, EstadoEnvio estado) {
        return envioRepository.findByIdUsuarioAndEstado(idUsuario, estado);
    }

    //Crear envio
   public Envio crear(Envio envio) {
        if (envioRepository.existsByIdOrden(envio.getIdOrden())) {
            throw new RuntimeException("La orden " + envio.getIdOrden() + " ya tiene un envio registrado");
        }

        // Verificar que la orden existe y esta confirmada
        Map<String, Object> orden;
        try {
         orden = ordenClient.obtenerPorId(envio.getIdOrden());
        } catch (Exception e) {
            throw new RuntimeException("Orden no encontrada con ID: " + envio.getIdOrden());
        }

        String estado = (String) orden.get("estado");
        if (!estado.equals("CONFIRMADA")) {
            throw new RuntimeException("Solo se pueden enviar ordenes en estado CONFIRMADA. Estado actual: " + estado);
        }

        // Obtener dirección del usuario automáticamente
        try {
            Map<String, Object> usuario = usuarioClient.obtenerPorId(envio.getIdUsuario());
            Map<String, Object> direccion = (Map<String, Object>) usuario.get("direccion");
            if (direccion != null) {
                 envio.setDireccion((String) direccion.get("calle"));
                envio.setCiudad((String) direccion.get("comuna"));
                envio.setRegion((String) direccion.get("region"));
            }
        } catch (Exception e) {
             throw new RuntimeException("Usuario no encontrado con ID: " + envio.getIdUsuario());
        }

        envio.setEstado(EstadoEnvio.PENDIENTE);
        return envioRepository.save(envio);
    }

    //Cambiar estado
    public Envio cambiarEstado(Integer id, EstadoEnvio nuevoEstado) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envio no encontrado con ID: " + id));

        if (envio.getEstado() == EstadoEnvio.ENTREGADO) {
            throw new RuntimeException("No se puede cambiar el estado de un envio ya entregado");
        }

        if (envio.getEstado() == EstadoEnvio.CANCELADO) {
            throw new RuntimeException("No se puede cambiar el estado de un envio cancelado");
        }

        envio.setEstado(nuevoEstado);
        return envioRepository.save(envio);
    }

    //Cancelar envio
    public Envio cancelar(Integer id) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envio no encontrado con ID: " + id));

        if (envio.getEstado() == EstadoEnvio.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un envio ya entregado");
        }

        envio.setEstado(EstadoEnvio.CANCELADO);
        return envioRepository.save(envio);
    }

    //DTO
    public EnvioDTO convertirADTO(Envio envio) {
        EnvioDTO dto = new EnvioDTO();
            dto.setId(envio.getId());
            dto.setIdOrden(envio.getIdOrden());
            dto.setIdUsuario(envio.getIdUsuario());
            dto.setEstado(envio.getEstado());
        return dto;
    }


}
