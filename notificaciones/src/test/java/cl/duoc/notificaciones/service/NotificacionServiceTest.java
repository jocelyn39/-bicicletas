package cl.duoc.notificaciones.service;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.notificaciones.dto.NotificacionDTO;
import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;
import cl.duoc.notificaciones.repository.NotificacionRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - NotificacionService")
class NotificacionServiceTest {

    @Mock
    private NotificacionRepository notificacionRepository;

    @InjectMocks
    private NotificacionService notificacionService;

    private Notificacion notificacion;

    @BeforeEach
    void setUp() {
        notificacion = new Notificacion();
        notificacion.setId(1);
        notificacion.setIdUsuario(5);
        notificacion.setTipo(TipoNotificacion.ORDEN);
        notificacion.setMensaje("Tu orden ha sido confirmada");
        notificacion.setLeida(false);
    }

    //obtenerTodas
    @Test
    @DisplayName("obtenerTodas - retorna lista con todas las notificaciones")
    void obtenerTodas_retornaLista() {
        // Given
        when(notificacionRepository.findAll()).thenReturn(List.of(notificacion));

        // When
        List<Notificacion> resultado = notificacionService.obtenerTodas();

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getMensaje()).isEqualTo("Tu orden ha sido confirmada");
        verify(notificacionRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("obtenerTodas - retorna lista vacía cuando no hay notificaciones")
    void obtenerTodas_listaVacia() {
        // Given
        when(notificacionRepository.findAll()).thenReturn(List.of());

        // When
        List<Notificacion> resultado = notificacionService.obtenerTodas();

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorId
    @Test
    @DisplayName("obtenerPorId - retorna notificacion cuando el ID existe")
    void obtenerPorId_existente_retornaNotificacion() {
        // Given
        when(notificacionRepository.findById(1)).thenReturn(Optional.of(notificacion));

        // When
        Optional<Notificacion> resultado = notificacionService.obtenerPorId(1);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("obtenerPorId - retorna vacío cuando el ID no existe")
    void obtenerPorId_noExistente_retornaVacio() {
        // Given
        when(notificacionRepository.findById(99)).thenReturn(Optional.empty());

        // When
        Optional<Notificacion> resultado = notificacionService.obtenerPorId(99);

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorUsuario
    @Test
    @DisplayName("obtenerPorUsuario - retorna notificaciones del usuario")
    void obtenerPorUsuario_retornaLista() {
        // Given
        when(notificacionRepository.findByIdUsuario(5)).thenReturn(List.of(notificacion));

        // When
        List<Notificacion> resultado = notificacionService.obtenerPorUsuario(5);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdUsuario()).isEqualTo(5);
    }

    //obtenerNoLeidasPorUsuario
    @Test
    @DisplayName("obtenerNoLeidasPorUsuario - retorna solo notificaciones no leidas del usuario")
    void obtenerNoLeidasPorUsuario_retornaNoLeidas() {
        // Given
        when(notificacionRepository.findByIdUsuarioAndLeidaFalse(5)).thenReturn(List.of(notificacion));

        // When
        List<Notificacion> resultado = notificacionService.obtenerNoLeidasPorUsuario(5);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getLeida()).isFalse();
    }

    @Test
    @DisplayName("obtenerNoLeidasPorUsuario - retorna lista vacía cuando todas están leidas")
    void obtenerNoLeidasPorUsuario_todasLeidas_retornaVacio() {
        // Given
        when(notificacionRepository.findByIdUsuarioAndLeidaFalse(5)).thenReturn(List.of());

        // When
        List<Notificacion> resultado = notificacionService.obtenerNoLeidasPorUsuario(5);

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorTipo
    @Test
    @DisplayName("obtenerPorTipo - retorna notificaciones del tipo indicado")
    void obtenerPorTipo_retornaLista() {
        // Given
        when(notificacionRepository.findByTipo(TipoNotificacion.ORDEN)).thenReturn(List.of(notificacion));

        // When
        List<Notificacion> resultado = notificacionService.obtenerPorTipo(TipoNotificacion.ORDEN);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTipo()).isEqualTo(TipoNotificacion.ORDEN);
    }

    //obtenerPorUsuarioYTipo
    @Test
    @DisplayName("obtenerPorUsuarioYTipo - retorna notificaciones filtradas por usuario y tipo")
    void obtenerPorUsuarioYTipo_retornaLista() {
        // Given
        when(notificacionRepository.findByIdUsuarioAndTipo(5, TipoNotificacion.ORDEN)).thenReturn(List.of(notificacion));

        // When
        List<Notificacion> resultado = notificacionService.obtenerPorUsuarioYTipo(5, TipoNotificacion.ORDEN);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdUsuario()).isEqualTo(5);
        assertThat(resultado.get(0).getTipo()).isEqualTo(TipoNotificacion.ORDEN);
    }

    //crear
    @Test
    @DisplayName("crear - guarda notificacion con leida=false por defecto")
    void crear_notificacionValida_guardaCorrectamente() {
        // Given
        when(notificacionRepository.save(any(Notificacion.class))).thenReturn(notificacion);

        // When
        Notificacion resultado = notificacionService.crear(notificacion);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getLeida()).isFalse();
        verify(notificacionRepository, times(1)).save(any(Notificacion.class));
    }

    //marcarLeida
    @Test
    @DisplayName("marcarLeida - marca notificacion como leida cuando el ID existe")
    void marcarLeida_idExistente_marcaCorrectamente() {
        // Given
        when(notificacionRepository.findById(1)).thenReturn(Optional.of(notificacion));
        when(notificacionRepository.save(any(Notificacion.class))).thenAnswer(i -> i.getArgument(0));

        // When
        Notificacion resultado = notificacionService.marcarLeida(1);

        // Then
        assertThat(resultado.getLeida()).isTrue();
        verify(notificacionRepository, times(1)).save(any(Notificacion.class));
    }

    @Test
    @DisplayName("marcarLeida - lanza excepción cuando el ID no existe")
    void marcarLeida_idNoExistente_lanzaExcepcion() {
        // Given
        when(notificacionRepository.findById(99)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> notificacionService.marcarLeida(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    //marcarTodasLeidas
    @Test
    @DisplayName("marcarTodasLeidas - marca todas las notificaciones del usuario como leidas")
    void marcarTodasLeidas_usuarioConNoLeidas_marcaTodasCorrectamente() {
        // Given
        Notificacion notificacion2 = new Notificacion();
        notificacion2.setId(2);
        notificacion2.setIdUsuario(5);
        notificacion2.setTipo(TipoNotificacion.PAGO);
        notificacion2.setMensaje("Tu pago fue procesado");
        notificacion2.setLeida(false);

        when(notificacionRepository.findByIdUsuarioAndLeidaFalse(5)).thenReturn(List.of(notificacion, notificacion2));
        when(notificacionRepository.saveAll(anyList())).thenAnswer(i -> i.getArgument(0));

        // When
        notificacionService.marcarTodasLeidas(5);

        // Then
        assertThat(notificacion.getLeida()).isTrue();
        assertThat(notificacion2.getLeida()).isTrue();
        verify(notificacionRepository, times(1)).saveAll(anyList());
    }

    @Test
    @DisplayName("marcarTodasLeidas - no hace nada cuando el usuario no tiene notificaciones no leidas")
    void marcarTodasLeidas_sinNoLeidas_noGuardaNada() {
        // Given
        when(notificacionRepository.findByIdUsuarioAndLeidaFalse(5)).thenReturn(List.of());

        // When
        notificacionService.marcarTodasLeidas(5);

        // Then
        verify(notificacionRepository, times(1)).saveAll(anyList());
    }

    //convertirADTO
    @Test
    @DisplayName("convertirADTO - mapea correctamente todos los campos del DTO")
    void convertirADTO_mapeaCamposCorrectamente() {
        // Given / When
        NotificacionDTO dto = notificacionService.convertirADTO(notificacion);

        // Then
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getIdUsuario()).isEqualTo(5);
        assertThat(dto.getTipo()).isEqualTo(TipoNotificacion.ORDEN);
        assertThat(dto.getMensaje()).isEqualTo("Tu orden ha sido confirmada");
        assertThat(dto.getLeida()).isFalse();
    }
}