package com.banco.microservicio.service;

import com.banco.microservicio.dto.MovimientoDTO;
import com.banco.microservicio.entity.Cuenta;
import com.banco.microservicio.entity.Movimiento;
import com.banco.microservicio.exception.ResourceNotFoundException;
import com.banco.microservicio.exception.SaldoNoDisponibleException;
import com.banco.microservicio.repository.CuentaRepository;
import com.banco.microservicio.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public MovimientoDTO crearMovimiento(MovimientoDTO movimientoDTO) {
        Cuenta cuenta = cuentaRepository.findById(movimientoDTO.getCuentaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + movimientoDTO.getCuentaId()));

        // Calcular el saldo actual de la cuenta
        BigDecimal saldoActual = calcularSaldoActual(cuenta);

        // Validar que el movimiento sea válido
        BigDecimal valorMovimiento = movimientoDTO.getValor();
        BigDecimal nuevoSaldo = saldoActual.add(valorMovimiento);

        // Si es débito (valor negativo) y el saldo es insuficiente
        if (valorMovimiento.compareTo(BigDecimal.ZERO) < 0 &&
                nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoNoDisponibleException("Saldo no disponible");
        }

        Movimiento movimiento = modelMapper.map(movimientoDTO, Movimiento.class);
        movimiento.setCuenta(cuenta);
        movimiento.setFecha(LocalDateTime.now());
        movimiento.setSaldo(nuevoSaldo);

        Movimiento movimientoGuardado = movimientoRepository.save(movimiento);
        return mapToDTO(movimientoGuardado);
    }

    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerTodosLosMovimientos() {
        return movimientoRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MovimientoDTO obtenerMovimientoPorId(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        return mapToDTO(movimiento);
    }

    @Transactional(readOnly = true)
    public List<MovimientoDTO> obtenerMovimientosPorCuenta(Long cuentaId) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + cuentaId));

        return movimientoRepository.findByCuentaCuentaId(cuentaId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public MovimientoDTO actualizarMovimiento(Long id, MovimientoDTO movimientoDTO) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));

        Cuenta cuenta = cuentaRepository.findById(movimientoDTO.getCuentaId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + movimientoDTO.getCuentaId()));

        movimiento.setTipoMovimiento(movimientoDTO.getTipoMovimiento());
        movimiento.setValor(movimientoDTO.getValor());
        movimiento.setCuenta(cuenta);

        Movimiento movimientoActualizado = movimientoRepository.save(movimiento);
        return mapToDTO(movimientoActualizado);
    }

    @Transactional
    public void eliminarMovimiento(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con ID: " + id));
        movimientoRepository.delete(movimiento);
    }

    private BigDecimal calcularSaldoActual(Cuenta cuenta) {
        List<Movimiento> movimientos = movimientoRepository.findByCuentaCuentaId(cuenta.getCuentaId());

        if (movimientos.isEmpty()) {
            return cuenta.getSaldoInicial();
        }

        // Retornar el saldo del último movimiento
        return movimientos.get(movimientos.size() - 1).getSaldo();
    }

    private MovimientoDTO mapToDTO(Movimiento movimiento) {
        MovimientoDTO dto = modelMapper.map(movimiento, MovimientoDTO.class);
        dto.setCuentaId(movimiento.getCuenta().getCuentaId());
        dto.setNumeroCuenta(movimiento.getCuenta().getNumeroCuenta());
        return dto;
    }
}