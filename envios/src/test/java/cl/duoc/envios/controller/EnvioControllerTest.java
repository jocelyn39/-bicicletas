package cl.duoc.envios.controller;

import cl.duoc.envios.dto.EnvioDTO;
import cl.duoc.envios.model.Envio;
import cl.duoc.envios.model.EstadoEnvio;
import cl.duoc.envios.service.EnvioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(EnvioController.class)
@DisplayName("Tests unitarios - EnvioController")
class EnvioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnvioService envioService;

    @Autowired
    private ObjectMapper objectMapper;

    private Envio envio;
    private EnvioDTO envioDTO;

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

        envioDTO = new EnvioDTO();
        envioDTO.setId(1);
        envioDTO.setIdOrden(10);
        envioDTO.setIdUsuario(5);
        envioDTO.setEstado(EstadoEnvio.PENDIENTE);
    }

    //GET/api/v1/envios
    @Test
    @DisplayName("GET /api/v1/envios - retorna 200 con lista de envios")
    void obtenerTodos_retorna200ConLista() throws Exception {
        //Given
        when(envioService.obtenerTodos()).thenReturn(List.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idOrden").value(10))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    //GET/api/v1/envios lista vacía
    @Test
    @DisplayName("GET /api/v1/envios - retorna 200 con lista vacía")
    void obtenerTodos_retorna200ListaVacia() throws Exception {
        //Given
        when(envioService.obtenerTodos()).thenReturn(List.of());

        //When /Then
        mockMvc.perform(get("/api/v1/envios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    //GET/api/v1/envios/{id}
    @Test
    @DisplayName("GET /api/v1/envios/{id} - retorna 200 cuando el ID existe")
    void obtenerPorId_idExistente_retorna200() throws Exception {
        //Given
        when(envioService.obtenerPorId(1)).thenReturn(Optional.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //GET/api/v1/envios/{id} no existe
    @Test
    @DisplayName("GET /api/v1/envios/{id} - retorna 404 cuando el ID no existe")
    void obtenerPorId_idNoExistente_retorna404() throws Exception {
        //Given
        when(envioService.obtenerPorId(99)).thenReturn(Optional.empty());

        //When /Then
        mockMvc.perform(get("/api/v1/envios/99"))
                .andExpect(status().isNotFound());
    }

    //GET/api/v1/envios/orden/{idOrden}
    @Test
    @DisplayName("GET /api/v1/envios/orden/{idOrden} - retorna 200 cuando la orden existe")
    void obtenerPorOrden_existente_retorna200() throws Exception {
        // Given
        when(envioService.obtenerPorOrden(10)).thenReturn(Optional.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios/orden/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //GET/api/v1/envios/orden/{idOrden} (no existe)
    @Test
    @DisplayName("GET /api/v1/envios/orden/{idOrden} - retorna 404 cuando la orden no existe")
    void obtenerPorOrden_noExistente_retorna404() throws Exception {
        //Given
        when(envioService.obtenerPorOrden(99)).thenReturn(Optional.empty());

        //When /Then
        mockMvc.perform(get("/api/v1/envios/orden/99"))
                .andExpect(status().isNotFound());
    }

    //GET/api/v1/envios/usuario/{idUsuario}
    @Test
    @DisplayName("GET /api/v1/envios/usuario/{idUsuario} - retorna 200 con envios del usuario")
    void obtenerPorUsuario_retorna200ConLista() throws Exception {
        //Given
        when(envioService.obtenerPorUsuario(5)).thenReturn(List.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios/usuario/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUsuario").value(5));
    }

    //GET/api/v1/envios/estado/{estado}
    @Test
    @DisplayName("GET /api/v1/envios/estado/{estado} - retorna 200 con envios por estado")
    void obtenerPorEstado_retorna200ConLista() throws Exception {
        //Given
        when(envioService.obtenerPorEstado(EstadoEnvio.PENDIENTE)).thenReturn(List.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios/estado/PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    //GET /api/v1/envios/usuario/{idUsuario}/estado/{estado}
    @Test
    @DisplayName("GET /api/v1/envios/usuario/{idUsuario}/estado/{estado} - retorna 200 con envios filtrados")
    void obtenerPorUsuarioYEstado_retorna200ConLista() throws Exception {
        //Given
        when(envioService.obtenerPorUsuarioYEstado(5, EstadoEnvio.PENDIENTE)).thenReturn(List.of(envio));
        when(envioService.convertirADTO(envio)).thenReturn(envioDTO);

        //When /Then
        mockMvc.perform(get("/api/v1/envios/usuario/5/estado/PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUsuario").value(5))
                .andExpect(jsonPath("$[0].estado").value("PENDIENTE"));
    }

    //POST/api/v1/envios
    @Test
    @DisplayName("POST /api/v1/envios - retorna 201 cuando se crea correctamente")
    void crear_envioValido_retorna201() throws Exception {
        //Given
        when(envioService.crear(any(Envio.class))).thenReturn(envio);

        //When /Then
        mockMvc.perform(post("/api/v1/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(envio)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idOrden").value(10));
    }

    //POST/api/v1/envios si hay orden duplicada
    @Test
    @DisplayName("POST /api/v1/envios - retorna 400 cuando la orden ya tiene envio")
    void crear_ordenDuplicada_retorna400() throws Exception {
        //Given
        when(envioService.crear(any(Envio.class)))
                .thenThrow(new RuntimeException("La orden 10 ya tiene un envio registrado"));

        //When /Then
        mockMvc.perform(post("/api/v1/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(envio)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("10")));
    }

    //POST/api/v1/envios  cuando la orden no este confirmada
    @Test
    @DisplayName("POST /api/v1/envios - retorna 400 cuando la orden no está confirmada")
    void crear_ordenNoConfirmada_retorna400() throws Exception {
        //Given
        when(envioService.crear(any(Envio.class)))
                .thenThrow(new RuntimeException("Solo se pueden enviar ordenes en estado CONFIRMADA"));

        //When /Then
        mockMvc.perform(post("/api/v1/envios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(envio)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("CONFIRMADA")));
    }

    //PATCH/api/v1/envios/{id}/estado
    @Test
    @DisplayName("PATCH /api/v1/envios/{id}/estado - retorna 200 cuando se cambia el estado correctamente")
    void cambiarEstado_idExistente_retorna200() throws Exception {
        //Given
        envio.setEstado(EstadoEnvio.DESPACHADO);
        when(envioService.cambiarEstado(eq(1), any(EstadoEnvio.class))).thenReturn(envio);

        //When /Then
        mockMvc.perform(patch("/api/v1/envios/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"DESPACHADO\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DESPACHADO"));
    }

    //PATCH/api/v1/envios/{id}/ estado entregado
    @Test
    @DisplayName("PATCH /api/v1/envios/{id}/estado - retorna 400 cuando el envio ya fue entregado")
    void cambiarEstado_envioEntregado_retorna400() throws Exception {
        //Given
        when(envioService.cambiarEstado(eq(1), any(EstadoEnvio.class)))
                .thenThrow(new RuntimeException("No se puede cambiar el estado de un envio ya entregado"));

        //When /Then
        mockMvc.perform(patch("/api/v1/envios/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("\"DESPACHADO\""))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("entregado")));
    }

    //PATCH/api/v1/envios/{id}/cancelar
    @Test
    @DisplayName("PATCH /api/v1/envios/{id}/cancelar - retorna 200 cuando se cancela correctamente")
    void cancelar_idExistente_retorna200() throws Exception {
        //Given
        envio.setEstado(EstadoEnvio.CANCELADO);
        when(envioService.cancelar(1)).thenReturn(envio);

        //When /Then
        mockMvc.perform(patch("/api/v1/envios/1/cancelar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
    }

    //PATCH/api/v1/envios/{id}/ cancelar entregado
    @Test
    @DisplayName("PATCH /api/v1/envios/{id}/cancelar - retorna 400 cuando el envio ya fue entregado")
    void cancelar_envioEntregado_retorna400() throws Exception {
        //Given
        when(envioService.cancelar(1))
                .thenThrow(new RuntimeException("No se puede cancelar un envio ya entregado"));

        //When /Then
        mockMvc.perform(patch("/api/v1/envios/1/cancelar"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("entregado")));
    }
}