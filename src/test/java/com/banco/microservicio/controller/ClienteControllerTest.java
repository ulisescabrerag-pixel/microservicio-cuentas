package com.banco.microservicio.controller;

import com.banco.microservicio.dto.ClienteDTO;
import com.banco.microservicio.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    private ClienteDTO clienteDTO;

    @BeforeEach
    void setUp() {
        clienteDTO = new ClienteDTO();
        clienteDTO.setClienteId(1L);
        clienteDTO.setNombre("Jose Lema");
        clienteDTO.setGenero("Masculino");
        clienteDTO.setEdad(35);
        clienteDTO.setIdentificacion("1234567890");
        clienteDTO.setDireccion("Otavalo sn y principal");
        clienteDTO.setTelefono("098254785");
        clienteDTO.setContrasena("1234");
        clienteDTO.setEstado(true);
    }

    @Test
    void testCrearCliente() throws Exception {
        // Given
        when(clienteService.crearCliente(any(ClienteDTO.class))).thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.genero").value("Masculino"))
                .andExpect(jsonPath("$.edad").value(35))
                .andExpect(jsonPath("$.identificacion").value("1234567890"))
                .andExpect(jsonPath("$.direccion").value("Otavalo sn y principal"))
                .andExpect(jsonPath("$.telefono").value("098254785"))
                .andExpect(jsonPath("$.estado").value(true));
    }

    @Test
    void testObtenerTodosLosClientes() throws Exception {
        // Given
        ClienteDTO cliente2 = new ClienteDTO();
        cliente2.setClienteId(2L);
        cliente2.setNombre("Marianela Montalvo");
        cliente2.setGenero("Femenino");
        cliente2.setEdad(30);
        cliente2.setIdentificacion("0987654321");
        cliente2.setDireccion("Amazonas y NNUU");
        cliente2.setTelefono("097548965");
        cliente2.setContrasena("5678");
        cliente2.setEstado(true);

        List<ClienteDTO> clientes = Arrays.asList(clienteDTO, cliente2);
        when(clienteService.obtenerTodosLosClientes()).thenReturn(clientes);

        // When & Then
        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Jose Lema"))
                .andExpect(jsonPath("$[1].nombre").value("Marianela Montalvo"))
                .andExpect(jsonPath("$[0].identificacion").value("1234567890"))
                .andExpect(jsonPath("$[1].identificacion").value("0987654321"));
    }

    @Test
    void testObtenerClientePorId() throws Exception {
        // Given
        when(clienteService.obtenerClientePorId(1L)).thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(get("/api/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.identificacion").value("1234567890"));
    }

    @Test
    void testActualizarCliente() throws Exception {
        // Given
        clienteDTO.setDireccion("Nueva Direccion");
        clienteDTO.setTelefono("099999999");

        when(clienteService.actualizarCliente(eq(1L), any(ClienteDTO.class)))
                .thenReturn(clienteDTO);

        // When & Then
        mockMvc.perform(put("/api/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.direccion").value("Nueva Direccion"))
                .andExpect(jsonPath("$.telefono").value("099999999"));
    }

    @Test
    void testEliminarCliente() throws Exception {
        // Given
        doNothing().when(clienteService).eliminarCliente(1L);

        // When & Then
        mockMvc.perform(delete("/api/clientes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testCrearClienteConDatosInvalidos() throws Exception {
        // Given - Cliente sin nombre (inválido)
        ClienteDTO clienteInvalido = new ClienteDTO();
        clienteInvalido.setGenero("Masculino");
        clienteInvalido.setEdad(35);
        // nombre = null (inválido)

        // When & Then
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteInvalido)))
                .andExpect(status().isBadRequest());
    }
}