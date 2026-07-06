package com.example.BIK_PAPAS20.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "orden_empleado")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenEmpleado {

    @EmbeddedId
    private OrdenEmpleadoId id = new OrdenEmpleadoId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idOrden")
    @JoinColumn(name = "id_orden")
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("idEmpleado")
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrdenEmpleadoId implements Serializable {
        @Column(name = "id_orden")
        private Long idOrden;

        @Column(name = "id_empleado")
        private Long idEmpleado;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof OrdenEmpleadoId)) return false;
            OrdenEmpleadoId that = (OrdenEmpleadoId) o;
            return Objects.equals(idOrden, that.idOrden) && Objects.equals(idEmpleado, that.idEmpleado);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idOrden, idEmpleado);
        }
    }
}
