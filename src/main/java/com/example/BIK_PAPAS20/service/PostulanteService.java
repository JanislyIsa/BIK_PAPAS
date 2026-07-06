package com.example.BIK_PAPAS20.service;

import com.example.BIK_PAPAS20.dto.PostulanteResumen;
import com.example.BIK_PAPAS20.modelo.Postulante;

import java.util.List;

public interface PostulanteService {

    List<PostulanteResumen> listarResumen();

    List<Postulante> listarSinContratar();

    Postulante registrar(String nombre, String apellido, String dni, String sexo,
                          String telefono, String direccion, String archivoCv);

    void evaluar(Long idPostulante, String estadoNombre);
}
