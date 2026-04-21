package com.pratonatela.controller;

import com.pratonatela.database.Data;
import com.pratonatela.model.Ingrediente;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ingredientes")
@CrossOrigin(origins = "*")
public class IngredienteController {

    @GetMapping
    public List<Ingrediente> listar() throws Exception {
        return Data.listarIngredientes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ingrediente> buscar(@PathVariable Long id) throws Exception {
        Ingrediente ing = Data.buscarIngredientePorId(id);
        return ing != null ? ResponseEntity.ok(ing) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> payload) {
        try {
            if (payload.get("nome") == null || payload.get("nome").toString().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome do ingrediente é obrigatório");
            }
            if (payload.get("gostoId") == null) {
                return ResponseEntity.badRequest().body("Gosto é obrigatório");
            }
            if (payload.get("precoMedio") == null) {
                return ResponseEntity.badRequest().body("Preço médio é obrigatório");
            }

            Ingrediente ing = new Ingrediente();
            ing.setNome(payload.get("nome").toString());
            ing.setGosto(Data.buscarGostoPorId(Long.valueOf(payload.get("gostoId").toString())));
            ing.setDesconto(payload.get("desconto") != null ? Double.valueOf(payload.get("desconto").toString()) : 0.0);
            ing.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            ing.setPrecoMedio(Double.valueOf(payload.get("precoMedio").toString()));
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                ing.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Ingrediente salvo = Data.criarIngrediente(ing);
            return ResponseEntity.ok(salvo);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao salvar ingrediente: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Ingrediente existente = Data.buscarIngredientePorId(id);
            if (existente == null) {
                return ResponseEntity.notFound().build();
            }
            if (payload.get("nome") == null || payload.get("nome").toString().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome do ingrediente é obrigatório");
            }
            existente.setNome(payload.get("nome").toString());
            if (payload.get("gostoId") != null) {
                existente.setGosto(Data.buscarGostoPorId(Long.valueOf(payload.get("gostoId").toString())));
            }
            existente.setDesconto(payload.get("desconto") != null ? Double.valueOf(payload.get("desconto").toString()) : 0.0);
            existente.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            existente.setPrecoMedio(Double.valueOf(payload.get("precoMedio").toString()));
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                existente.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Data.atualizarIngrediente(id, existente);
            return ResponseEntity.ok(Data.buscarIngredientePorId(id));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao atualizar ingrediente: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) throws Exception {
        if (Data.isIngredienteEmUso(id)) {
            return ResponseEntity.badRequest().body("Ingrediente está em uso em receitas.");
        }
        Data.excluirIngrediente(id);
        return ResponseEntity.ok().build();
    }
}