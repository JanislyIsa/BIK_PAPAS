package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.OrdenEmpleado;
import com.example.BIK_PAPAS20.modelo.OrdenEmpleado.OrdenEmpleadoId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdenEmpleadoRepository extends JpaRepository<OrdenEmpleado, OrdenEmpleadoId> {
}
