package com.devsenior.Clase3.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.Clase3.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long>{
    
}
