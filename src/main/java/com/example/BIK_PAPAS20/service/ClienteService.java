package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteService {
    List<Cliente> listarTodos();
    Optional<Cliente> buscarPorId(Long id);
    Cliente guardar(Cliente cliente);
    void eliminar(Long id);
}
