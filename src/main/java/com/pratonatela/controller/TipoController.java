package com.pratonatela.controller;

import com.pratonatela.database.Data;
import com.pratonatela.model.Tipo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tipos")
@CrossOrigin(origins = "*")
public class TipoController {

    @GetMapping
    public List<Tipo> listar() throws Exception {
        return Data.listarTipos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tipo> buscar(@PathVariable Long id) throws Exception {
        Tipo t = Data.buscarTipoPorId(id);
        return t != null ? ResponseEntity.ok(t) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> payload) {
        try {
            if (payload.get("nome") == null || payload.get("nome").toString().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome do tipo é obrigatório");
            }
            Tipo tipo = new Tipo();
            tipo.setNome(payload.get("nome").toString());
            tipo.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                tipo.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Tipo salvo = Data.criarTipo(tipo);
            return ResponseEntity.ok(salvo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao salvar tipo: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Tipo existente = Data.buscarTipoPorId(id);
            if (existente == null) {
                return ResponseEntity.notFound().build();
            }
            existente.setNome(payload.get("nome").toString());
            existente.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                existente.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Data.atualizarTipo(id, existente);
            return ResponseEntity.ok(Data.buscarTipoPorId(id));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao atualizar tipo: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) throws Exception {
        if (Data.isTipoEmUso(id)) {
            return ResponseEntity.badRequest().body("Tipo está em uso por receitas.");
        }
        Data.excluirTipo(id);
        return ResponseEntity.ok().build();
    }
}