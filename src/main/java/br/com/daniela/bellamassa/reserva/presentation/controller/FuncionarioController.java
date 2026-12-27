package br.com.daniela.bellamassa.reserva.presentation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class FuncionarioController {

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("status", "online", "aplicacao", "Bella Massa");
    }
}