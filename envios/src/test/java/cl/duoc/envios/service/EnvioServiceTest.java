package cl.duoc.envios.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.envios.client.OrdenClient;
import cl.duoc.envios.client.UsuarioClient;
import cl.duoc.envios.dto.EnvioDTO;
import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;
import cl.duoc.envios.repository.EnvioRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - EnvioService")
class EnvioServiceTest {

    @Mock
    private EnvioRepository envioRepository;

    @Mock
    private OrdenClient ordenClient;

    @Mock
    private UsuarioClient usuarioClient;

    @InjectMocks
    private EnvioService envioService;

    private Envio envio;

    @BeforeEach
    void setUp() {
        envio = new Envio();
        envio.setId(1);
        envio.setIdOrden(10);
        envio.setIdUsuario(5);
        envio.setEstado(EstadoEnvio.PENDIENTE);
        envio.setDireccion("Av. Principal 123");
        envio.setCiudad("Santiago");
        envio.setRegion("Metropolitana");
    }

    //obtenerTodos
    @Test
    @DisplayName("obtenerTodos - retorna lista con todos los envios")
    void obtenerTodos_retornaLista() {
        //Given
        when(envioRepository.findAll()).thenReturn(List.of(envio));

        //When
        List<Envio> resultado = envioService.obtenerTodos();

        //Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdOrden()).isEqualTo(10);
        verify(envioRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("obtenerTodos - retorna lista vacía cuando no hay envios")
    void obtenerTodos_listaVacia() {
        //Given
        when(envioRepository.findAll()).thenReturn(List.of());

        //When
        List<Envio> resultado = envioService.obtenerTodos();

        //Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorId
    @Test
    @DisplayName("obtenerPorId - retorna envio cuando el ID existe")
    void obtenerPorId_existente_retornaEnvio() {
        //Given
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));

        //When
        Optional<Envio> resultado = envioService.obtenerPorId(1);

        //Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("obtenerPorId - retorna vacío cuando el ID no existe")
    void obtenerPorId_noExistente_retornaVacio() {
        //Given
        when(envioRepository.findById(99)).thenReturn(Optional.empty());

        //When
        Optional<Envio> resultado = envioService.obtenerPorId(99);

        //Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorOrden
    @Test
    @DisplayName("obtenerPorOrden - retorna envio cuando la orden existe")
    void obtenerPorOrden_existente_retornaEnvio() {
        //Given
        when(envioRepository.findByIdOrden(10)).thenReturn(Optional.of(envio));

        //When
        Optional<Envio> resultado = envioService.obtenerPorOrden(10);

        //Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getIdOrden()).isEqualTo(10);
    }

    @Test
    @DisplayName("obtenerPorOrden - retorna vacío cuando la orden no existe")
    void obtenerPorOrden_noExistente_retornaVacio() {
        //Given
        when(envioRepository.findByIdOrden(99)).thenReturn(Optional.empty());

        //When
        Optional<Envio> resultado = envioService.obtenerPorOrden(99);

        //Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorUsuario
    @Test
    @DisplayName("obtenerPorUsuario - retorna envios del usuario")
    void obtenerPorUsuario_retornaLista() {
        //Given
        when(envioRepository.findByIdUsuario(5)).thenReturn(List.of(envio));

        //When
        List<Envio> resultado = envioService.obtenerPorUsuario(5);

        //Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdUsuario()).isEqualTo(5);
    }

    //obtenerPorEstado
    @Test
    @DisplayName("obtenerPorEstado - retorna envios con el estado indicado")
    void obtenerPorEstado_retornaLista() {
        //Given
        when(envioRepository.findByEstado(EstadoEnvio.PENDIENTE)).thenReturn(List.of(envio));

        //When
        List<Envio> resultado = envioService.obtenerPorEstado(EstadoEnvio.PENDIENTE);

        //Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getEstado()).isEqualTo(EstadoEnvio.PENDIENTE);
    }

    //obtenerPorUsuarioYEstado
    @Test
    @DisplayName("obtenerPorUsuarioYEstado - retorna envios filtrados por usuario y estado")
    void obtenerPorUsuarioYEstado_retornaLista() {
        //Given
        when(envioRepository.findByIdUsuarioAndEstado(5, EstadoEnvio.PENDIENTE)).thenReturn(List.of(envio));

        //When
        List<Envio> resultado = envioService.obtenerPorUsuarioYEstado(5, EstadoEnvio.PENDIENTE);

        //Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdUsuario()).isEqualTo(5);
        assertThat(resultado.get(0).getEstado()).isEqualTo(EstadoEnvio.PENDIENTE);
    }

    //Crear
    @Test
    @DisplayName("crear - guarda envio cuando la orden está confirmada y usuario existe")
    void crear_ordenConfirmadaYUsuarioExistente_guardaCorrectamente() {
        //Given
        Map<String, Object> orden = new HashMap<>();
        orden.put("estado", "CONFIRMADA");

        Map<String, Object> direccion = new HashMap<>();
        direccion.put("calle", "Av. Principal");
        direccion.put("comuna", "Santiago");
        direccion.put("region", "Metropolitana");

        Map<String, Object> usuario = new HashMap<>();
        usuario.put("direccion", direccion);

        when(envioRepository.existsByIdOrden(10)).thenReturn(false);
        when(ordenClient.obtenerPorId(10)).thenReturn(orden);
        when(usuarioClient.obtenerPorId(5)).thenReturn(usuario);
        when(envioRepository.save(any(Envio.class))).thenReturn(envio);

        //When
        Envio resultado = envioService.crear(envio);

        //Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getEstado()).isEqualTo(EstadoEnvio.PENDIENTE);
        verify(envioRepository, times(1)).save(any(Envio.class));
    }

    @Test
    @DisplayName("crear - lanza excepción cuando la orden ya tiene envio (regla de negocio)")
    void crear_ordenDuplicada_lanzaExcepcion() {
        //Given
        when(envioRepository.existsByIdOrden(10)).thenReturn(true);

        //When /Then
        assertThatThrownBy(() -> envioService.crear(envio))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("10");

        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear - lanza excepción cuando la orden no está confirmada (regla de negocio)")
    void crear_ordenNoConfirmada_lanzaExcepcion() {
        //Given
        Map<String, Object> orden = new HashMap<>();
        orden.put("estado", "PENDIENTE");

        when(envioRepository.existsByIdOrden(10)).thenReturn(false);
        when(ordenClient.obtenerPorId(10)).thenReturn(orden);

        //When /Then
        assertThatThrownBy(() -> envioService.crear(envio))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("CONFIRMADA");

        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("crear - lanza excepción cuando la orden no existe")
    void crear_ordenNoExistente_lanzaExcepcion() {
        //Given
        when(envioRepository.existsByIdOrden(10)).thenReturn(false);
        when(ordenClient.obtenerPorId(10)).thenThrow(new RuntimeException("Not found"));

        //When /Then
        assertThatThrownBy(() -> envioService.crear(envio))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Orden no encontrada");

        verify(envioRepository, never()).save(any());
    }

    //cambiarEstado
    @Test
    @DisplayName("cambiarEstado - cambia estado correctamente cuando el envio existe")
    void cambiarEstado_idExistente_cambiaCorrectamente() {
        // Given
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));
        when(envioRepository.save(any(Envio.class))).thenAnswer(i -> i.getArgument(0));

        // When
        Envio resultado = envioService.cambiarEstado(1, EstadoEnvio.DESPACHADO);

        // Then
        assertThat(resultado.getEstado()).isEqualTo(EstadoEnvio.DESPACHADO);
        verify(envioRepository, times(1)).save(any(Envio.class));
    }

    @Test
    @DisplayName("cambiarEstado - lanza excepción cuando el envio ya fue entregado (regla de negocio)")
    void cambiarEstado_envioEntregado_lanzaExcepcion() {
        // Given
        envio.setEstado(EstadoEnvio.ENTREGADO);
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));

        // When / Then
        assertThatThrownBy(() -> envioService.cambiarEstado(1, EstadoEnvio.DESPACHADO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("entregado");

        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("cambiarEstado - lanza excepción cuando el envio está cancelado (regla de negocio)")
    void cambiarEstado_envioCancelado_lanzaExcepcion() {
        // Given
        envio.setEstado(EstadoEnvio.CANCELADO);
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));

        // When / Then
        assertThatThrownBy(() -> envioService.cambiarEstado(1, EstadoEnvio.DESPACHADO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("cancelado");

        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("cambiarEstado - lanza excepción cuando el ID no existe")
    void cambiarEstado_idNoExistente_lanzaExcepcion() {
        // Given
        when(envioRepository.findById(99)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> envioService.cambiarEstado(99, EstadoEnvio.DESPACHADO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    //cancelar
    @Test
    @DisplayName("cancelar - cancela envio correctamente cuando el envio existe")
    void cancelar_idExistente_cancelaCorrectamente() {
        // Given
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));
        when(envioRepository.save(any(Envio.class))).thenAnswer(i -> i.getArgument(0));

        // When
        Envio resultado = envioService.cancelar(1);

        // Then
        assertThat(resultado.getEstado()).isEqualTo(EstadoEnvio.CANCELADO);
        verify(envioRepository, times(1)).save(any(Envio.class));
    }

    @Test
    @DisplayName("cancelar - lanza excepción cuando el envio ya fue entregado (regla de negocio)")
    void cancelar_envioEntregado_lanzaExcepcion() {
        // Given
        envio.setEstado(EstadoEnvio.ENTREGADO);
        when(envioRepository.findById(1)).thenReturn(Optional.of(envio));

        // When / Then
        assertThatThrownBy(() -> envioService.cancelar(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("entregado");

        verify(envioRepository, never()).save(any());
    }

    @Test
    @DisplayName("cancelar - lanza excepción cuando el ID no existe")
    void cancelar_idNoExistente_lanzaExcepcion() {
        // Given
        when(envioRepository.findById(99)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> envioService.cancelar(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    //convertirADTO
    @Test
    @DisplayName("convertirADTO - mapea correctamente todos los campos del DTO")
    void convertirADTO_mapeaCamposCorrectamente() {
        // Given / When
        EnvioDTO dto = envioService.convertirADTO(envio);

        // Then
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getIdOrden()).isEqualTo(10);
        assertThat(dto.getIdUsuario()).isEqualTo(5);
        assertThat(dto.getEstado()).isEqualTo(EstadoEnvio.PENDIENTE);
    }
}