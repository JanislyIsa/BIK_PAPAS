package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.modelo.Usuario;

public interface LogAccesoService {
    void registrarExito(String username, Usuario usuario, String ip);
    void registrarFallo(String username, String motivo, String ip);
}
