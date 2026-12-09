package com.devsenior.banco.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.banco.model.Cuenta;


public interface CuentaRepository extends JpaRepository<Cuenta, Long>{
   
    // Query methods
    List<Cuenta> findByUsuarioId(Long usuarioId);

    // tarea investigar qué otro tipo de metodo (mas avanzados) me permite expresar JPA
}
