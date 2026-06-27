package cl.duoc.notificaciones.controller;

import cl.duoc.notificaciones.dto.NotificacionDTO;
import cl.duoc.notificaciones.model.Notificacion;
import cl.duoc.notificaciones.model.TipoNotificacion;
import cl.duoc.notificaciones.service.NotificacionService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificacionController.class)
@DisplayName("Tests unitarios - NotificacionController")
class NotificacionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificacionService notificacionService;

    @Autowired
    private ObjectMapper objectMapper;

    private Notificacion notificacion;
    private NotificacionDTO notificacionDTO;

    @BeforeEach
    void setUp() {
        notificacion = new Notificacion();
        notificacion.setId(1);
        notificacion.setIdUsuario(5);
        notificacion.setTipo(TipoNotificacion.ORDEN);
        notificacion.setMensaje("Tu orden ha sido confirmada");
        notificacion.setLeida(false);

        notificacionDTO = new NotificacionDTO();
        notificacionDTO.setId(1);
        notificacionDTO.setIdUsuario(5);
        notificacionDTO.setTipo(TipoNotificacion.ORDEN);
        notificacionDTO.setMensaje("Tu orden ha sido confirmada");
        notificacionDTO.setLeida(false);
    }

    //GET /api/v1/notificaciones
    @Test
    @DisplayName("GET /api/v1/notificaciones - retorna 200 con lista de notificaciones")
    void obtenerTodas_retorna200ConLista() throws Exception {
        // Given
        when(notificacionService.obtenerTodas()).thenReturn(List.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mensaje").value("Tu orden ha sido confirmada"))
                .andExpect(jsonPath("$[0].leida").value(false));
    }

    //GET /api/v1/notificaciones lista vacía
    @Test
    @DisplayName("GET /api/v1/notificaciones - retorna 200 con lista vacía")
    void obtenerTodas_retorna200ListaVacia() throws Exception {
        // Given
        when(notificacionService.obtenerTodas()).thenReturn(List.of());

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    //GET /api/v1/notificaciones/{id}
    @Test
    @DisplayName("GET /api/v1/notificaciones/{id} - retorna 200 cuando el ID existe")
    void obtenerPorId_idExistente_retorna200() throws Exception {
        // Given
        when(notificacionService.obtenerPorId(1)).thenReturn(Optional.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tipo").value("ORDEN"));
    }

    //GET /api/v1/notificaciones/{id} no existe
    @Test
    @DisplayName("GET /api/v1/notificaciones/{id} - retorna 404 cuando el ID no existe")
    void obtenerPorId_idNoExistente_retorna404() throws Exception {
        // Given
        when(notificacionService.obtenerPorId(99)).thenReturn(Optional.empty());

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/99"))
                .andExpect(status().isNotFound());
    }

    //GET /api/v1/notificaciones/usuario/{idUsuario}
    @Test
    @DisplayName("GET /api/v1/notificaciones/usuario/{idUsuario} - retorna 200 con notificaciones del usuario")
    void obtenerPorUsuario_retorna200ConLista() throws Exception {
        // Given
        when(notificacionService.obtenerPorUsuario(5)).thenReturn(List.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/usuario/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idUsuario").value(5));
    }

    //GET /api/v1/notificaciones/usuario/{idUsuario}/no-leidas
    @Test
    @DisplayName("GET /api/v1/notificaciones/usuario/{idUsuario}/no-leidas - retorna 200 con no leidas")
    void obtenerNoLeidas_retorna200ConNoLeidas() throws Exception {
        // Given
        when(notificacionService.obtenerNoLeidasPorUsuario(5)).thenReturn(List.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/usuario/5/no-leidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].leida").value(false));
    }

    //GET /api/v1/notificaciones/tipo/{tipo}
    @Test
    @DisplayName("GET /api/v1/notificaciones/tipo/{tipo} - retorna 200 con notificaciones del tipo")
    void obtenerPorTipo_retorna200ConLista() throws Exception {
        // Given
        when(notificacionService.obtenerPorTipo(TipoNotificacion.ORDEN)).thenReturn(List.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/tipo/ORDEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("ORDEN"));
    }

    //GET /api/v1/notificaciones/usuario/{idUsuario}/tipo/{tipo}
    @Test
    @DisplayName("GET /api/v1/notificaciones/usuario/{idUsuario}/tipo/{tipo} - retorna 200 filtrado")
    void obtenerPorUsuarioYTipo_retorna200ConLista() throws Exception {
        // Given
        when(notificacionService.obtenerPorUsuarioYTipo(5, TipoNotificacion.ORDEN)).thenReturn(List.of(notificacion));
        when(notificacionService.convertirADTO(notificacion)).thenReturn(notificacionDTO);

        // When / Then
        mockMvc.perform(get("/api/v1/notificaciones/usuario/5/tipo/ORDEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("ORDEN"))
                .andExpect(jsonPath("$[0].idUsuario").value(5));
    }

    //POST /api/v1/notificaciones
    @Test
    @DisplayName("POST /api/v1/notificaciones - retorna 201 cuando se crea correctamente")
    void crear_notificacionValida_retorna201() throws Exception {
        // Given
        when(notificacionService.crear(any(Notificacion.class))).thenReturn(notificacion);

        // When / Then
        mockMvc.perform(post("/api/v1/notificaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notificacion)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mensaje").value("Tu orden ha sido confirmada"));
    }

    //PATCH /api/v1/notificaciones/{id}/leer
    @Test
    @DisplayName("PATCH /api/v1/notificaciones/{id}/leer - retorna 200 cuando se marca como leida")
    void marcarLeida_idExistente_retorna200() throws Exception {
        // Given
        notificacion.setLeida(true);
        when(notificacionService.marcarLeida(1)).thenReturn(notificacion);

        // When / Then
        mockMvc.perform(patch("/api/v1/notificaciones/1/leer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.leida").value(true));
    }

    //PATCH /api/v1/notificaciones/{id}/leer no existe
    @Test
    @DisplayName("PATCH /api/v1/notificaciones/{id}/leer - retorna 404 cuando el ID no existe")
    void marcarLeida_idNoExistente_retorna404() throws Exception {
        // Given
        when(notificacionService.marcarLeida(99))
                .thenThrow(new RuntimeException("Notificacion no encontrada con ID: 99"));

        // When / Then
        mockMvc.perform(patch("/api/v1/notificaciones/99/leer"))
                .andExpect(status().isNotFound());
    }

    //PATCH /api/v1/notificaciones/usuario/{idUsuario}/leer-todas
    @Test
    @DisplayName("PATCH /api/v1/notificaciones/usuario/{idUsuario}/leer-todas - retorna 200 correctamente")
    void marcarTodasLeidas_retorna200() throws Exception {
        // Given
        doNothing().when(notificacionService).marcarTodasLeidas(5);

        // When / Then
        mockMvc.perform(patch("/api/v1/notificaciones/usuario/5/leer-todas"))
                .andExpect(status().isOk())
                .andExpect(content().string("Todas las notificaciones marcadas como leidas"));
    }
}