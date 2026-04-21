package com.pratonatela.controller;

import com.pratonatela.database.Data;
import com.pratonatela.model.Gosto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/gostos")
@CrossOrigin(origins = "*")
public class GostoController {

    @GetMapping
    public List<Gosto> listar() throws Exception {
        return Data.listarGostos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Gosto> buscar(@PathVariable Long id) throws Exception {
        Gosto g = Data.buscarGostoPorId(id);
        return g != null ? ResponseEntity.ok(g) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Gosto gosto) throws Exception {
        return ResponseEntity.ok(Data.criarGosto(gosto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Gosto dados) throws Exception {
        Gosto existente = Data.buscarGostoPorId(id);
        if (existente == null) return ResponseEntity.notFound().build();
        Data.atualizarGosto(id, dados);
        return ResponseEntity.ok(Data.buscarGostoPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) throws Exception {
        if (Data.isGostoEmUso(id)) {
            return ResponseEntity.badRequest().body("Gosto está em uso por ingredientes.");
        }
        Data.excluirGosto(id);
        return ResponseEntity.ok().build();
    }
}