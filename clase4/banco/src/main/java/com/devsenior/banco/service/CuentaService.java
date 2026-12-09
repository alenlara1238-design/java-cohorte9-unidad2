package com.devsenior.banco.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.devsenior.banco.model.Cuenta;
import com.devsenior.banco.model.Usuario;
import com.devsenior.banco.repository.CuentaRepository;
import com.devsenior.banco.repository.UsuarioRepository;

@Service
public class CuentaService {

    private final CuentaRepository cuentaRepo;
    private final UsuarioRepository usuarioRepo;

   

    public CuentaService(CuentaRepository cuentaRepo, UsuarioRepository usuarioRepo){
        this.cuentaRepo = cuentaRepo;
        this.usuarioRepo = usuarioRepo;
    }


    public Cuenta crearCuenta(Long usuarioId, Cuenta cuenta){
        //aqi se expresa una regla:
        //1. No se puede crear una cuenta de un usuario inexistente.
        Usuario usuario = this.usuarioRepo.findById(usuarioId)
                            .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));
            
        //aqui asociamos el usuario a su cuenta.
        cuenta.setUsuario_id(usuario);

        //ahora sí la guardamos.
        return this.cuentaRepo.save(cuenta);
    }


    public List<Cuenta> listarPorUsuario(Long usuarioId){
        return this.cuentaRepo.findByUsuarioId(usuarioId);
    }

    public Optional<Cuenta> buscarPorId(Long id){
        return this.cuentaRepo.findById(id);
    }

    //Implementar el delete.

}
