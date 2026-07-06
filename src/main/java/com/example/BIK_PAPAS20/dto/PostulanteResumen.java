package com.example.BIK_PAPAS20.dto;

public class PostulanteResumen {
    private Long idPostulante;
    private String nombreCompleto;
    private String dni;
    private String telefono;
    private String correo;
    private String estadoEvaluacion; // "aprobado" | "no aprobado" | "en evaluacion"

    public PostulanteResumen(Long idPostulante, String nombreCompleto, String dni,
                              String telefono, String correo, String estadoEvaluacion) {
        this.idPostulante = idPostulante;
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.telefono = telefono;
        this.correo = correo;
        this.estadoEvaluacion = estadoEvaluacion;
    }

    public Long getIdPostulante() { return idPostulante; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getDni() { return dni; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getEstadoEvaluacion() { return estadoEvaluacion; }
}
