package com.example.BIK_PAPAS20.dto;

public class AsistenciaFila {
    private Long idEmpleado;
    private String nombreCompleto;
    private String iniciales;
    private String horaIngreso; // "HH:mm" o null
    private String horaSalida;  // "HH:mm" o null
    private Long diasTrabajadosMes;

    public AsistenciaFila(Long idEmpleado, String nombreCompleto, String iniciales,
                           String horaIngreso, String horaSalida, Long diasTrabajadosMes) {
        this.idEmpleado = idEmpleado;
        this.nombreCompleto = nombreCompleto;
        this.iniciales = iniciales;
        this.horaIngreso = horaIngreso;
        this.horaSalida = horaSalida;
        this.diasTrabajadosMes = diasTrabajadosMes;
    }

    public Long getIdEmpleado() { return idEmpleado; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getIniciales() { return iniciales; }
    public String getHoraIngreso() { return horaIngreso; }
    public String getHoraSalida() { return horaSalida; }
    public Long getDiasTrabajadosMes() { return diasTrabajadosMes; }
}
