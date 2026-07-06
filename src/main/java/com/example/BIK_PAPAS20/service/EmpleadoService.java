package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Empleado;

import java.util.List;
import java.util.Optional;

public interface EmpleadoService {
    List<Empleado> listarTodos();
    Optional<Empleado> buscarPorId(Long id);
    Empleado guardar(Empleado empleado);
    void eliminar(Long id);
}
