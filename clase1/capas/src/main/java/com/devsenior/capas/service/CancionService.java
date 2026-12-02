package com.devsenior.capas.service;

import org.springframework.stereotype.Service;

import com.devsenior.capas.model.Cancion;
import com.devsenior.capas.repository.CancionRepository;

@Service 
public class CancionService {

        private final CancionRepository repo;

        public CancionService(CancionRepository repo){
            this.repo = repo;
        }

        public Cancion obtenerCancionDestacada(){
          return  this.repo.obtenerCanciones().get(0);
        }
}
