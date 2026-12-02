package com.devsenior.helloSpringboot;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController //anotación que sirve para indicarle a springboot que esta clase se 
//puede comunicar con 
public class SaludoController {
    
    @GetMapping("/")
    public String prueba(){
        return "hola";
    }


    @GetMapping("/java")
    public String java(){
        return "Estoy aprendiendo Spring boot";
    }

    @GetMapping("/estudio")
    public String universidad(){
        return "Programacion web";
    }

}
