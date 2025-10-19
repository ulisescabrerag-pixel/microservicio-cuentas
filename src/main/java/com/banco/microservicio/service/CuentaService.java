package com.banco.microservicio.service;

import com.banco.microservicio.dto.CuentaDTO;
import com.banco.microservicio.entity.Cliente;
import com.banco.microservicio.entity.Cuenta;
import com.banco.microservicio.exception.BusinessException;
import com.banco.microservicio.exception.ResourceNotFoundException;
import com.banco.microservicio.repository.ClienteRepository;
import com.banco.microservicio.repository.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public CuentaDTO crearCuenta(CuentaDTO cuentaDTO) {
        if (cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
            throw new BusinessException("Ya existe una cuenta con el número: " + cuentaDTO.getNumeroCuenta());
        }

        Cliente cliente = clienteRepository.findById(cuentaDTO.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + cuentaDTO.getClienteId()));

        Cuenta cuenta = modelMapper.map(cuentaDTO, Cuenta.class);
        cuenta.setCliente(cliente);

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);
        return mapToDTO(cuentaGuardada);
    }

    @Transactional(readOnly = true)
    public List<CuentaDTO> obtenerTodasLasCuentas() {
        return cuentaRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CuentaDTO obtenerCuentaPorId(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));
        return mapToDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public CuentaDTO obtenerCuentaPorNumero(String numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + numeroCuenta));
        return mapToDTO(cuenta);
    }

    @Transactional(readOnly = true)
    public List<CuentaDTO> obtenerCuentasPorCliente(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + clienteId));

        return cuentaRepository.findByClienteClienteId(clienteId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CuentaDTO actualizarCuenta(Long id, CuentaDTO cuentaDTO) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));

        if (!cuenta.getNumeroCuenta().equals(cuentaDTO.getNumeroCuenta()) &&
                cuentaRepository.existsByNumeroCuenta(cuentaDTO.getNumeroCuenta())) {
            throw new BusinessException("Ya existe una cuenta con el número: " + cuentaDTO.getNumeroCuenta());
        }

        Cliente cliente = clienteRepository.findById(cuentaDTO.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + cuentaDTO.getClienteId()));

        cuenta.setNumeroCuenta(cuentaDTO.getNumeroCuenta());
        cuenta.setTipoCuenta(cuentaDTO.getTipoCuenta());
        cuenta.setSaldoInicial(cuentaDTO.getSaldoInicial());
        cuenta.setEstado(cuentaDTO.getEstado());
        cuenta.setCliente(cliente);

        Cuenta cuentaActualizada = cuentaRepository.save(cuenta);
        return mapToDTO(cuentaActualizada);
    }

    @Transactional
    public void eliminarCuenta(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con ID: " + id));
        cuentaRepository.delete(cuenta);
    }

    private CuentaDTO mapToDTO(Cuenta cuenta) {
        CuentaDTO dto = modelMapper.map(cuenta, CuentaDTO.class);
        dto.setClienteId(cuenta.getCliente().getClienteId());
        dto.setNombreCliente(cuenta.getCliente().getNombre());
        return dto;
    }
}