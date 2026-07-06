package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Orden;

import java.util.List;
import java.util.Optional;

public interface OrdenService {
    List<Orden> listarTodas();
    List<Orden> listarPorEstado(String estado);
    Optional<Orden> buscarPorId(Long id);
    Orden crear(Orden orden);
    Orden actualizarEstado(Long idOrden, String nuevoEstado);
    void eliminar(Long id);
}
