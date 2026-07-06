package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "log_acceso")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogAcceso {

    @Id
    @SequenceGenerator(name = "seq_log_acceso_gen", sequenceName = "seq_log_acceso", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_log_acceso_gen")
    @Column(name = "id_log")
    private Long idLog;

    @Column(name = "username_intento", length = 100, nullable = false)
    private String usernameIntento;

    @Column(name = "exitoso", nullable = false)
    private Integer exitoso;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();

    @Column(name = "ip_origen", length = 45)
    private String ipOrigen;

    @Column(name = "motivo_fallo", length = 255)
    private String motivoFallo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    public void setExitosoBoolean(boolean exitoso) {
        this.exitoso = exitoso ? 1 : 0;
    }

    public boolean isExitosoBoolean() {
        return Integer.valueOf(1).equals(this.exitoso);
    }
}