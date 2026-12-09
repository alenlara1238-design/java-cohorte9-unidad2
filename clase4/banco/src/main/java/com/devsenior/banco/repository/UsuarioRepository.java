package com.devsenior.banco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsenior.banco.model.Usuario;

public interface UsuarioRepository  extends JpaRepository<Usuario, Long>{

}
