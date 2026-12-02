package com.devsenior.capas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.capas.service.CancionService;

@RestController 
public class CancionController {

    private final CancionService service;

    public CancionController(CancionService service){
        this.service = service;
    }

    @GetMapping("/cancion")
    public String obtenerCancionDestacada(){
       return this.service.obtenerCancionDestacada().getTitulo();
    }

}
