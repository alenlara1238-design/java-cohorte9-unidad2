package com.devsenior.banco.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.devsenior.banco.model.Usuario;
import com.devsenior.banco.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository repo;

    public UsuarioService(UsuarioRepository repo){
        this.repo = repo;
    }

    public Usuario guardar(Usuario usuario){
        //tarea: expresar reglas de negocio (validaciones aquí), antes de guardar el usuario.
        //1. El nombre es obligatorio usuario.getNombre().isEmpty() return ...
        return this.repo.save(usuario);
    }

    public List<Usuario> listar(){
        return this.repo.findAll();
    }

    public Optional<Usuario> buscarPorId(Long id){
        return this.repo.findById(id);
    }


    public void eliminar(Long id){
        this.repo.deleteById(id);
    }


}
