package com.devsenior.banco.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.banco.model.Usuario;
import com.devsenior.banco.service.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService){
        this.usuarioService = usuarioService;
    }


    @PostMapping
    public ResponseEntity<Usuario> crear(
        @RequestBody Usuario usuario
    ){
        return ResponseEntity.ok(usuarioService.guardar(usuario));
    }


    // implenentar el resto del controller.
}
