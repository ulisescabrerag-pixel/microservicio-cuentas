package com.banco.microservicio.controller;

import com.banco.microservicio.dto.MovimientoDTO;
import com.banco.microservicio.service.MovimientoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MovimientoService movimientoService;

    private MovimientoDTO movimientoDTO;

    @BeforeEach
    void setUp() {
        movimientoDTO = new MovimientoDTO();
        movimientoDTO.setMovimientoId(1L);
        movimientoDTO.setFecha(LocalDateTime.of(2022, 2, 10, 14, 15, 0));
        movimientoDTO.setTipoMovimiento("Deposito");
        movimientoDTO.setValor(new BigDecimal("600.00"));
        movimientoDTO.setSaldo(new BigDecimal("700.00"));
        movimientoDTO.setCuentaId(1L);
        movimientoDTO.setNumeroCuenta("225487");
    }

    @Test
    void testCrearMovimiento() throws Exception {
        // Given
        when(movimientoService.crearMovimiento(any(MovimientoDTO.class)))
                .thenReturn(movimientoDTO);

        // When & Then
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movimientoId").value(1))
                .andExpect(jsonPath("$.tipoMovimiento").value("Deposito"))
                .andExpect(jsonPath("$.valor").value(600.00))
                .andExpect(jsonPath("$.saldo").value(700.00))
                .andExpect(jsonPath("$.cuentaId").value(1))
                .andExpect(jsonPath("$.numeroCuenta").value("225487"));
    }

    @Test
    void testObtenerTodosLosMovimientos() throws Exception {
        // Given
        MovimientoDTO movimiento2 = new MovimientoDTO();
        movimiento2.setMovimientoId(2L);
        movimiento2.setFecha(LocalDateTime.of(2022, 2, 8, 16, 45, 0));
        movimiento2.setTipoMovimiento("Retiro");
        movimiento2.setValor(new BigDecimal("-540.00"));
        movimiento2.setSaldo(new BigDecimal("0.00"));
        movimiento2.setCuentaId(2L);
        movimiento2.setNumeroCuenta("496825");

        List<MovimientoDTO> movimientos = Arrays.asList(movimientoDTO, movimiento2);
        when(movimientoService.obtenerTodosLosMovimientos()).thenReturn(movimientos);

        // When & Then
        mockMvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("Deposito"))
                .andExpect(jsonPath("$[1].tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$[0].valor").value(600.00))
                .andExpect(jsonPath("$[1].valor").value(-540.00));
    }

    @Test
    void testObtenerMovimientoPorId() throws Exception {
        // Given
        when(movimientoService.obtenerMovimientoPorId(1L)).thenReturn(movimientoDTO);

        // When & Then
        mockMvc.perform(get("/api/movimientos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientoId").value(1))
                .andExpect(jsonPath("$.tipoMovimiento").value("Deposito"))
                .andExpect(jsonPath("$.valor").value(600.00))
                .andExpect(jsonPath("$.saldo").value(700.00));
    }

    @Test
    void testObtenerMovimientosPorCuenta() throws Exception {
        // Given
        List<MovimientoDTO> movimientos = Arrays.asList(movimientoDTO);
        when(movimientoService.obtenerMovimientosPorCuenta(1L)).thenReturn(movimientos);

        // When & Then
        mockMvc.perform(get("/api/movimientos/cuenta/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].cuentaId").value(1))
                .andExpect(jsonPath("$[0].numeroCuenta").value("225487"));
    }

    @Test
    void testActualizarMovimiento() throws Exception {
        // Given
        movimientoDTO.setTipoMovimiento("Deposito Modificado");
        movimientoDTO.setValor(new BigDecimal("650.00"));

        when(movimientoService.actualizarMovimiento(eq(1L), any(MovimientoDTO.class)))
                .thenReturn(movimientoDTO);

        // When & Then
        mockMvc.perform(put("/api/movimientos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.movimientoId").value(1))
                .andExpect(jsonPath("$.tipoMovimiento").value("Deposito Modificado"))
                .andExpect(jsonPath("$.valor").value(650.00));
    }

    @Test
    void testEliminarMovimiento() throws Exception {
        // Given
        doNothing().when(movimientoService).eliminarMovimiento(1L);

        // When & Then
        mockMvc.perform(delete("/api/movimientos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testCrearMovimientoConDatosInvalidos() throws Exception {
        // Given - Movimiento sin valor (inválido)
        MovimientoDTO movimientoInvalido = new MovimientoDTO();
        movimientoInvalido.setTipoMovimiento("Deposito");
        movimientoInvalido.setCuentaId(1L);
        // valor = null (inválido)

        // When & Then
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movimientoInvalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCrearMovimientoDeposito() throws Exception {
        // Given - Depósito (valor positivo)
        MovimientoDTO deposito = new MovimientoDTO();
        deposito.setMovimientoId(3L);
        deposito.setFecha(LocalDateTime.now());
        deposito.setTipoMovimiento("Deposito");
        deposito.setValor(new BigDecimal("500.00"));
        deposito.setSaldo(new BigDecimal("1500.00"));
        deposito.setCuentaId(1L);

        when(movimientoService.crearMovimiento(any(MovimientoDTO.class)))
                .thenReturn(deposito);

        // When & Then
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deposito)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(500.00))
                .andExpect(jsonPath("$.saldo").value(1500.00));
    }

    @Test
    void testCrearMovimientoRetiro() throws Exception {
        // Given - Retiro (valor negativo)
        MovimientoDTO retiro = new MovimientoDTO();
        retiro.setMovimientoId(4L);
        retiro.setFecha(LocalDateTime.now());
        retiro.setTipoMovimiento("Retiro");
        retiro.setValor(new BigDecimal("-200.00"));
        retiro.setSaldo(new BigDecimal("800.00"));
        retiro.setCuentaId(1L);

        when(movimientoService.crearMovimiento(any(MovimientoDTO.class)))
                .thenReturn(retiro);

        // When & Then
        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(retiro)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$.valor").value(-200.00))
                .andExpect(jsonPath("$.saldo").value(800.00));
    }
}