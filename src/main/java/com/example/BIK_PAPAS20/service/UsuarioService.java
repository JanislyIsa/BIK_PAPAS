package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Usuario;

import java.util.List;

public interface UsuarioService {
    Usuario guardarUsuario(Usuario usuario);
    Usuario buscarPorUsername(String username);
    List<Usuario> listarTodos();
    void eliminar(Long idUsuario);
}
