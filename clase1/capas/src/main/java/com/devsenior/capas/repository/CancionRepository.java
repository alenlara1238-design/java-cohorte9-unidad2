package com.devsenior.capas.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.devsenior.capas.model.Cancion;

@Repository 
public class CancionRepository {

    public List<Cancion> obtenerCanciones(){
        return List.of(new Cancion("Bohemian Rapsody"));
    }
}
