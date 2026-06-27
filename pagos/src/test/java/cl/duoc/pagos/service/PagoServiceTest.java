package cl.duoc.pagos.service;

import java.math.BigDecimal;
import java.util.List;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.duoc.pagos.client.OrdenClient;
import cl.duoc.pagos.dto.PagoDTO;
import cl.duoc.pagos.model.EstadoOrden;
import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;
import cl.duoc.pagos.repository.PagoRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - PagoService")
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private OrdenClient ordenClient;

    @InjectMocks
    private PagoService pagoService;

    private Pago pago;

    @BeforeEach
    void setUp() {
        pago = new Pago();
        pago.setId(1);
        pago.setIdOrden(10);
        pago.setMetodoPago(MetodoPago.TARJETA);
        pago.setEstado(EstadoPago.PENDIENTE);
        pago.setMonto(new BigDecimal("99990.00"));
    }

    //obtenerTodos
    @Test
    @DisplayName("obtenerTodos - retorna lista con todos los pagos")
    void obtenerTodos_retornaLista() {
        // Given
        when(pagoRepository.findAll()).thenReturn(List.of(pago));

        // When
        List<Pago> resultado = pagoService.obtenerTodos();

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getIdOrden()).isEqualTo(10);
        verify(pagoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("obtenerTodos - retorna lista vacía cuando no hay pagos")
    void obtenerTodos_listaVacia() {
        // Given
        when(pagoRepository.findAll()).thenReturn(List.of());

        // When
        List<Pago> resultado = pagoService.obtenerTodos();

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorId
    @Test
    @DisplayName("obtenerPorId - retorna pago cuando el ID existe")
    void obtenerPorId_existente_retornaPago() {
        // Given
        when(pagoRepository.findById(1)).thenReturn(Optional.of(pago));

        // When
        Optional<Pago> resultado = pagoService.obtenerPorId(1);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getId()).isEqualTo(1);
    }

    @Test
    @DisplayName("obtenerPorId - retorna vacío cuando el ID no existe")
    void obtenerPorId_noExistente_retornaVacio() {
        // Given
        when(pagoRepository.findById(99)).thenReturn(Optional.empty());

        // When
        Optional<Pago> resultado = pagoService.obtenerPorId(99);

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorOrden
    @Test
    @DisplayName("obtenerPorOrden - retorna pago cuando la orden existe")
    void obtenerPorOrden_existente_retornaPago() {
        // Given
        when(pagoRepository.findByIdOrden(10)).thenReturn(Optional.of(pago));

        // When
        Optional<Pago> resultado = pagoService.obtenerPorOrden(10);

        // Then
        assertThat(resultado).isPresent();
        assertThat(resultado.get().getIdOrden()).isEqualTo(10);
    }

    @Test
    @DisplayName("obtenerPorOrden - retorna vacío cuando la orden no tiene pago")
    void obtenerPorOrden_noExistente_retornaVacio() {
        // Given
        when(pagoRepository.findByIdOrden(99)).thenReturn(Optional.empty());

        // When
        Optional<Pago> resultado = pagoService.obtenerPorOrden(99);

        // Then
        assertThat(resultado).isEmpty();
    }

    //obtenerPorEstado
    @Test
    @DisplayName("obtenerPorEstado - retorna pagos con el estado indicado")
    void obtenerPorEstado_retornaLista() {
        // Given
        when(pagoRepository.findByEstado(EstadoPago.PENDIENTE)).thenReturn(List.of(pago));

        // When
        List<Pago> resultado = pagoService.obtenerPorEstado(EstadoPago.PENDIENTE);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getEstado()).isEqualTo(EstadoPago.PENDIENTE);
    }

    //obtenerPorMetodoPago
    @Test
    @DisplayName("obtenerPorMetodoPago - retorna pagos del método indicado")
    void obtenerPorMetodoPago_retornaLista() {
        // Given
        when(pagoRepository.findByMetodoPago(MetodoPago.TARJETA)).thenReturn(List.of(pago));

        // When
        List<Pago> resultado = pagoService.obtenerPorMetodoPago(MetodoPago.TARJETA);

        // Then
        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getMetodoPago()).isEqualTo(MetodoPago.TARJETA);
    }

    //crear
    @Test
    @DisplayName("crear - guarda pago con estado PENDIENTE cuando la orden no tiene pago")
    void crear_ordenSinPago_guardaCorrectamente() {
        // Given
        when(pagoRepository.existsByIdOrden(10)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);

        // When
        Pago resultado = pagoService.crear(pago);

        // Then
        assertThat(resultado).isNotNull();
        assertThat(resultado.getEstado()).isEqualTo(EstadoPago.PENDIENTE);
        verify(pagoRepository, times(1)).save(any(Pago.class));
    }

    @Test
    @DisplayName("crear - lanza excepción cuando la orden ya tiene pago (regla de negocio)")
    void crear_ordenConPago_lanzaExcepcion() {
        // Given
        when(pagoRepository.existsByIdOrden(10)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> pagoService.crear(pago))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("10");

        verify(pagoRepository, never()).save(any());
    }

    //completar
    @Test
    @DisplayName("completar - completa pago y confirma la orden cuando está PENDIENTE")
    void completar_pagoPendiente_completaYConfirmaOrden() {
        // Given
        when(pagoRepository.findById(1)).thenReturn(Optional.of(pago));
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        doNothing().when(ordenClient).cambiarEstado(10, EstadoOrden.CONFIRMADA);

        // When
        Pago resultado = pagoService.completar(1);

        // Then
        assertThat(resultado.getEstado()).isEqualTo(EstadoPago.COMPLETADO);
        verify(ordenClient, times(1)).cambiarEstado(10, EstadoOrden.CONFIRMADA);
        verify(pagoRepository, times(1)).save(any(Pago.class));
    }

    @Test
    @DisplayName("completar - lanza excepción cuando el pago no está PENDIENTE (regla de negocio)")
    void completar_pagoNoEsPendiente_lanzaExcepcion() {
        // Given
        pago.setEstado(EstadoPago.COMPLETADO);
        when(pagoRepository.findById(1)).thenReturn(Optional.of(pago));

        // When / Then
        assertThatThrownBy(() -> pagoService.completar(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PENDIENTE");

        verify(pagoRepository, never()).save(any());
        verify(ordenClient, never()).cambiarEstado(any(), any());
    }

    @Test
    @DisplayName("completar - lanza excepción cuando el ID no existe")
    void completar_idNoExistente_lanzaExcepcion() {
        // Given
        when(pagoRepository.findById(99)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> pagoService.completar(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    //rechazar
    @Test
    @DisplayName("rechazar - rechaza pago y deja orden en PENDIENTE cuando está PENDIENTE")
    void rechazar_pagoPendiente_rechazaYDejaOrdenPendiente() {
        // Given
        when(pagoRepository.findById(1)).thenReturn(Optional.of(pago));
        when(pagoRepository.save(any(Pago.class))).thenReturn(pago);
        doNothing().when(ordenClient).cambiarEstado(10, EstadoOrden.PENDIENTE);

        // When
        Pago resultado = pagoService.rechazar(1);

        // Then
        assertThat(resultado.getEstado()).isEqualTo(EstadoPago.RECHAZADO);
        verify(ordenClient, times(1)).cambiarEstado(10, EstadoOrden.PENDIENTE);
        verify(pagoRepository, times(1)).save(any(Pago.class));
    }

    @Test
    @DisplayName("rechazar - lanza excepción cuando el pago no está PENDIENTE (regla de negocio)")
    void rechazar_pagoNoEsPendiente_lanzaExcepcion() {
        // Given
        pago.setEstado(EstadoPago.RECHAZADO);
        when(pagoRepository.findById(1)).thenReturn(Optional.of(pago));

        // When / Then
        assertThatThrownBy(() -> pagoService.rechazar(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PENDIENTE");

        verify(pagoRepository, never()).save(any());
        verify(ordenClient, never()).cambiarEstado(any(), any());
    }

    @Test
    @DisplayName("rechazar - lanza excepción cuando el ID no existe")
    void rechazar_idNoExistente_lanzaExcepcion() {
        // Given
        when(pagoRepository.findById(99)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> pagoService.rechazar(99))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    //convertirADTO
    @Test
    @DisplayName("convertirADTO - mapea correctamente todos los campos del DTO")
    void convertirADTO_mapeaCamposCorrectamente() {
        // Given / When
        PagoDTO dto = pagoService.convertirADTO(pago);

        // Then
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getIdOrden()).isEqualTo(10);
        assertThat(dto.getEstado()).isEqualTo(EstadoPago.PENDIENTE);
        assertThat(dto.getMonto()).isEqualTo(new BigDecimal("99990.00"));
    }
}