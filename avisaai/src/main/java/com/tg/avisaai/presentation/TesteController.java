package com.tg.avisaai.presentation;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tg.avisaai.infrastructure.persistence.TesteRepository;
import com.tg.avisaai.model.Usuario.Teste;

@RestController
@RequestMapping("teste")
public class TesteController {
    
    @Autowired
    private TesteRepository a;
    @GetMapping("a1")
    public List<Teste> enviarTeste(){

        return a.findAllByCategory("Lucas");
    }
}
