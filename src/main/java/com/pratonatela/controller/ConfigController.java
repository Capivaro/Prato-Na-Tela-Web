package com.pratonatela.controller;

import com.pratonatela.database.Data;
import com.pratonatela.model.Config;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "*")
public class ConfigController {

    @GetMapping
    public Config buscar() throws Exception {
        Config config = new Config();
        config.setSaldo(Data.getSaldo());
        return config;
    }

    @PutMapping
    public ResponseEntity<Config> atualizar(@RequestBody Map<String, Double> body) throws Exception {
        double saldo = body.getOrDefault("saldo", 0.0);
        Data.setSaldo(saldo);
        Config config = new Config();
        config.setSaldo(saldo);
        return ResponseEntity.ok(config);
    }
}