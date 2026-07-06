package com.example.BIK_PAPAS20.dto;

public class EmpleadoResumen {
    private Long idEmpleado;
    private String nombreCompleto;
    private String dni;
    private String iniciales;

    public EmpleadoResumen(Long idEmpleado, String nombreCompleto, String dni, String iniciales) {
        this.idEmpleado = idEmpleado;
        this.nombreCompleto = nombreCompleto;
        this.dni = dni;
        this.iniciales = iniciales;
    }

    public Long getIdEmpleado() { return idEmpleado; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getDni() { return dni; }
    public String getIniciales() { return iniciales; }
}
