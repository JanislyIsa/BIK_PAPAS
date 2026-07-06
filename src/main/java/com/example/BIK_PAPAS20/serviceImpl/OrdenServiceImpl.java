package com.example.BIK_PAPAS20.serviceImpl;

import com.example.BIK_PAPAS20.modelo.Orden;
import com.example.BIK_PAPAS20.repository.OrdenRepository;
import com.example.BIK_PAPAS20.service.OrdenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrdenServiceImpl implements OrdenService {

    private final OrdenRepository ordenRepository;

    public OrdenServiceImpl(OrdenRepository ordenRepository) {
        this.ordenRepository = ordenRepository;
    }

    @Override
    public List<Orden> listarTodas() {
        return ordenRepository.findAll();
    }

    @Override
    public List<Orden> listarPorEstado(String estado) {
        return ordenRepository.findByEstado(estado);
    }

    @Override
    public Optional<Orden> buscarPorId(Long id) {
        return ordenRepository.findById(id);
    }

    @Override
    @Transactional
    public Orden crear(Orden orden) {
        return ordenRepository.save(orden);
    }

    @Override
    @Transactional
    public Orden actualizarEstado(Long idOrden, String nuevoEstado) {
        Orden orden = ordenRepository.findById(idOrden)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada: " + idOrden));
        orden.setEstado(nuevoEstado);
        return ordenRepository.save(orden);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        ordenRepository.deleteById(id);
    }
}
