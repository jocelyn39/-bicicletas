package cl.duoc.pagos.controller;

import cl.duoc.pagos.dto.PagoDTO;
import cl.duoc.pagos.model.EstadoPago;
import cl.duoc.pagos.model.MetodoPago;
import cl.duoc.pagos.model.Pago;
import cl.duoc.pagos.service.PagoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(PagoController.class)
@DisplayName("Tests unitarios - PagoController")
class PagoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PagoService pagoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Pago pago;
    private PagoDTO pagoDTO;

    @BeforeEach
    void setUp() {
        pago = new Pago();
        pago.setId(1);
        pago.setIdOrden(10);
        pago.setMetodoPago(MetodoPago.TARJETA);
        pago.setEstado(EstadoPago.PENDIENTE);
        pago.setMonto(new BigDecimal("99990.00"));

        pagoDTO = new PagoDTO();
        pagoDTO.setId(1);
        pagoDTO.setIdOrden(10);
        pagoDTO.setEstado(EstadoPago.PENDIENTE);
        pagoDTO.setMonto(new BigDecimal("99990.00"));
    }

    //GET /api/v1/pagos
    @Test
    @DisplayName("GET /api/v1/pagos - retorna 200 con lista de pagos")
    void obtenerTodos_retorna200ConLista() throws Exception {
        // Given
        when(pagoService.obtenerTodos()).thenReturn(List.of(pago));
        when(pagoService.convertirADTO(pago)).thenReturn(pagoDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/pagos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idOrden").value(10))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    //GET /api/v1/pagos lista vacía
    @Test
    @DisplayName("GET /api/v1/pagos - retorna 200 con lista vacía")
    void obtenerTodos_retorna200ListaVacia() throws Exception {
        // Given
        when(pagoService.obtenerTodos()).thenReturn(List.of());

        // When / Then
        mockMvc.perform(get("/api/v1/pagos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    //GET /api/v1/pagos/{id}
    @Test
    @DisplayName("GET /api/v1/pagos/{id} - retorna 200 cuando el ID existe")
    void obtenerPorId_idExistente_retorna200() throws Exception {
        // Given
        when(pagoService.obtenerPorId(1)).thenReturn(Optional.of(pago));
        when(pagoService.convertirADTO(pago)).thenReturn(pagoDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //GET /api/v1/pagos/{id} no existe
    @Test
    @DisplayName("GET /api/v1/pagos/{id} - retorna 404 cuando el ID no existe")
    void obtenerPorId_idNoExistente_retorna404() throws Exception {
        // Given
        when(pagoService.obtenerPorId(99)).thenReturn(Optional.empty());

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/99"))
                .andExpect(status().isNotFound());
    }

    //GET /api/v1/pagos/orden/{idOrden}
    @Test
    @DisplayName("GET /api/v1/pagos/orden/{idOrden} - retorna 200 cuando la orden tiene pago")
    void obtenerPorOrden_existente_retorna200() throws Exception {
        // Given
        when(pagoService.obtenerPorOrden(10)).thenReturn(Optional.of(pago));
        when(pagoService.convertirADTO(pago)).thenReturn(pagoDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/orden/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //GET /api/v1/pagos/orden/{idOrden} no existe
    @Test
    @DisplayName("GET /api/v1/pagos/orden/{idOrden} - retorna 404 cuando la orden no tiene pago")
    void obtenerPorOrden_noExistente_retorna404() throws Exception {
        // Given
        when(pagoService.obtenerPorOrden(99)).thenReturn(Optional.empty());

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/orden/99"))
                .andExpect(status().isNotFound());
    }

    //GET /api/v1/pagos/estado/{estado}
    @Test
    @DisplayName("GET /api/v1/pagos/estado/{estado} - retorna 200 con pagos por estado")
    void obtenerPorEstado_retorna200ConLista() throws Exception {
        // Given
        when(pagoService.obtenerPorEstado(EstadoPago.PENDIENTE)).thenReturn(List.of(pago));
        when(pagoService.convertirADTO(pago)).thenReturn(pagoDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/estado/PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    //GET /api/v1/pagos/metodo/{metodoPago}
    @Test
    @DisplayName("GET /api/v1/pagos/metodo/{metodoPago} - retorna 200 con pagos por método")
    void obtenerPorMetodoPago_retorna200ConLista() throws Exception {
        // Given
        when(pagoService.obtenerPorMetodoPago(MetodoPago.TARJETA)).thenReturn(List.of(pago));
        when(pagoService.convertirADTO(pago)).thenReturn(pagoDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/pagos/metodo/TARJETA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idOrden").value(10));
    }

    //POST /api/v1/pagos
    @Test
    @DisplayName("POST /api/v1/pagos - retorna 201 cuando se crea correctamente")
    void crear_pagoValido_retorna201() throws Exception {
        // Given
        when(pagoService.crear(any(Pago.class))).thenReturn(pago);

        // When / Then
        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pago)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //POST /api/v1/pagos orden duplicada
    @Test
    @DisplayName("POST /api/v1/pagos - retorna 400 cuando la orden ya tiene pago")
    void crear_ordenConPago_retorna400() throws Exception {
        // Given
        when(pagoService.crear(any(Pago.class)))
                .thenThrow(new RuntimeException("La orden 10 ya tiene un pago registrado"));

        // When / Then
        mockMvc.perform(post("/api/v1/pagos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pago)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("10")));
    }

    //PATCH /api/v1/pagos/{id}/completar
    @Test
    @DisplayName("PATCH /api/v1/pagos/{id}/completar - retorna 200 cuando se completa correctamente")
    void completar_pagoPendiente_retorna200() throws Exception {
        // Given
        pago.setEstado(EstadoPago.COMPLETADO);
        when(pagoService.completar(1)).thenReturn(pago);

        // When / Then
        mockMvc.perform(patch("/api/v1/pagos/1/completar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETADO"));
    }

    //PATCH /api/v1/pagos/{id}/completar no pendiente
    @Test
    @DisplayName("PATCH /api/v1/pagos/{id}/completar - retorna 400 cuando el pago no está PENDIENTE")
    void completar_pagoNoEsPendiente_retorna400() throws Exception {
        // Given
        when(pagoService.completar(1))
                .thenThrow(new RuntimeException("Solo se pueden completar pagos en estado PENDIENTE"));

        // When / Then
        mockMvc.perform(patch("/api/v1/pagos/1/completar"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("PENDIENTE")));
    }

    //PATCH /api/v1/pagos/{id}/rechazar
    @Test
    @DisplayName("PATCH /api/v1/pagos/{id}/rechazar - retorna 200 cuando se rechaza correctamente")
    void rechazar_pagoPendiente_retorna200() throws Exception {
        // Given
        pago.setEstado(EstadoPago.RECHAZADO);
        when(pagoService.rechazar(1)).thenReturn(pago);

        // When / Then
        mockMvc.perform(patch("/api/v1/pagos/1/rechazar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("RECHAZADO"));
    }

    //PATCH /api/v1/pagos/{id}/rechazar no pendiente
    @Test
    @DisplayName("PATCH /api/v1/pagos/{id}/rechazar - retorna 400 cuando el pago no está PENDIENTE")
    void rechazar_pagoNoEsPendiente_retorna400() throws Exception {
        // Given
        when(pagoService.rechazar(1))
                .thenThrow(new RuntimeException("Solo se pueden rechazar pagos en estado PENDIENTE"));

        // When / Then
        mockMvc.perform(patch("/api/v1/pagos/1/rechazar"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("PENDIENTE")));
    }
}