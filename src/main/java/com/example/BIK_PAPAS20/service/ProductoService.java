package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoService {
    List<Producto> listarTodos();
    List<Producto> listarDisponibles();
    Optional<Producto> buscarPorId(Long id);
    Producto guardar(Producto producto);
    void eliminar(Long id);
}
