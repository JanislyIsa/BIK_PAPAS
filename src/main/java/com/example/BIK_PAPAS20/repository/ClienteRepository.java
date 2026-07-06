package com.example.BIK_PAPAS20.repository;

import com.example.BIK_PAPAS20.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
}
