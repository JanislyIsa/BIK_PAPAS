package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    @Query("SELECT COUNT(e) FROM Empleado e WHERE e.estadoEmpleado.nombre = 'activo'")
    long countActivos();

    @Query("SELECT e FROM Empleado e " +
           "JOIN FETCH e.postulante p " +
           "JOIN FETCH p.persona per " +
           "JOIN FETCH e.estadoEmpleado est " +
           "WHERE est.nombre = 'activo' " +
           "ORDER BY per.apellido, per.nombre")
    List<Empleado> findActivosOrdenados();

    @Query("SELECT e FROM Empleado e " +
           "JOIN FETCH e.postulante p " +
           "JOIN FETCH p.persona per " +
           "JOIN FETCH e.estadoEmpleado est " +
           "ORDER BY per.apellido, per.nombre")
    List<Empleado> findTodosOrdenados();
}
