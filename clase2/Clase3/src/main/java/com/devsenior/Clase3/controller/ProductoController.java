package com.devsenior.Clase3.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsenior.Clase3.model.Producto;
import com.devsenior.Clase3.service.ProductoService;

@RestController 
@RequestMapping("/api/productos")
public class ProductoController {

    private ProductoService service;

    public ProductoController(ProductoService service){
        this.service = service;
    }

    @GetMapping
    public List<Producto> obtenerProductos(){
        return service.obtenerProductos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id){
        Producto producto = service.obtenerProductoPorId(id);

        if(producto == null){
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(producto);
    }

    @PostMapping 
    public ResponseEntity<Producto> crearProducto(@RequestBody Producto producto){
        Producto productoCreado = service.crearProducto(producto);

        return ResponseEntity.status(201).body(productoCreado);
    }

}
