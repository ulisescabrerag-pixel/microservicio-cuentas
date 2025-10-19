package com.banco.microservicio.service;

import com.banco.microservicio.dto.ReporteDTO;
import com.banco.microservicio.entity.Cliente;
import com.banco.microservicio.entity.Movimiento;
import com.banco.microservicio.exception.ResourceNotFoundException;
import com.banco.microservicio.repository.ClienteRepository;
import com.banco.microservicio.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final MovimientoRepository movimientoRepository;
    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<ReporteDTO> generarEstadoCuenta(Long clienteId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + clienteId));

        List<Movimiento> movimientos = movimientoRepository.findByClienteAndFechaBetween(
                clienteId, fechaInicio, fechaFin
        );

        return movimientos.stream()
                .map(movimiento -> {
                    ReporteDTO reporte = new ReporteDTO();
                    reporte.setFecha(movimiento.getFecha());
                    reporte.setCliente(cliente.getNombre());
                    reporte.setNumeroCuenta(movimiento.getCuenta().getNumeroCuenta());
                    reporte.setTipo(movimiento.getCuenta().getTipoCuenta());
                    reporte.setSaldoInicial(movimiento.getCuenta().getSaldoInicial());
                    reporte.setEstado(movimiento.getCuenta().getEstado());
                    reporte.setMovimiento(movimiento.getValor());
                    reporte.setSaldoDisponible(movimiento.getSaldo());
                    return reporte;
                })
                .collect(Collectors.toList());
    }
}