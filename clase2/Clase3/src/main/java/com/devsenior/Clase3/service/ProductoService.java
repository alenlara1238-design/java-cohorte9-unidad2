package com.devsenior.Clase3.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.devsenior.Clase3.model.Producto;
import com.devsenior.Clase3.repository.ProductoRepository;

@Service 
public class ProductoService {

    private ProductoRepository repo;


    //ERROR: instanciación de la dependencia en constructor.
    /*public ProductoService(){
        repo = new ProductoRepository();
    }*/

    //inyeccion de dependecia por constructor.
    public ProductoService(ProductoRepository repo){
        this.repo = repo;
    }


    public List<Producto> obtenerProductos(){
        return repo.findAll();
    }


    public Producto obtenerProductoPorId(Long id){
        return repo.findById(id).orElse(null);
    }

    public Producto crearProducto(Producto producto){
        
        
        if(producto.getNombre() == null || producto.getNombre().isBlank()){
            throw new IllegalArgumentException("El nombrre dle producto es obligatorio");
        }

        if(producto.getPrecio() == null || producto.getPrecio() < 0){
            throw new IllegalArgumentException("El precio del producto es obligatorio");
        }

        return repo.save(producto);
    }

    


}
