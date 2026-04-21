package com.pratonatela.controller;

import com.pratonatela.database.Data;
import com.pratonatela.model.Receita;
import com.pratonatela.model.ReceitaIngrediente;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/receitas")
@CrossOrigin(origins = "*")
public class ReceitaController {

    @GetMapping
    public List<Receita> listar() throws Exception {
        return Data.listarReceitas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Receita> buscar(@PathVariable Long id) throws Exception {
        Receita r = Data.buscarReceitaPorId(id);
        return r != null ? ResponseEntity.ok(r) : ResponseEntity.notFound().build();
    }

    @GetMapping("/filtrar")
    public List<Receita> filtrar(
            @RequestParam(required = false) Long tipoId,
            @RequestParam(required = false) Long gostoId,
            @RequestParam(required = false) Double notaMin,
            @RequestParam(required = false) Double precoMax) throws Exception {
        return Data.filtrarReceitas(tipoId, gostoId, notaMin, precoMax);
    }

    @SuppressWarnings("unchecked")
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody Map<String, Object> payload) {
        try {
            if (payload.get("nome") == null || payload.get("nome").toString().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Nome da receita é obrigatório");
            }
            if (payload.get("tipoId") == null) {
                return ResponseEntity.badRequest().body("Tipo é obrigatório");
            }
            if (payload.get("gostoId") == null) {
                return ResponseEntity.badRequest().body("Gosto é obrigatório");
            }
            if (payload.get("precoMedio") == null) {
                return ResponseEntity.badRequest().body("Preço médio é obrigatório");
            }

            Receita receita = new Receita();
            receita.setNome(payload.get("nome").toString());
            receita.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            receita.setPrecoMedio(Double.valueOf(payload.get("precoMedio").toString()));
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                receita.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Long tipoId = Long.valueOf(payload.get("tipoId").toString());
            Long gostoId = Long.valueOf(payload.get("gostoId").toString());
            receita.setTipo(Data.buscarTipoPorId(tipoId));
            receita.setGosto(Data.buscarGostoPorId(gostoId));

            List<Map<String, Object>> ings = (List<Map<String, Object>>) payload.get("ingredientes");
            List<ReceitaIngrediente> ingredientes = new java.util.ArrayList<>();
            if (ings != null) {
                for (Map<String, Object> ri : ings) {
                    if (ri.get("ingredienteId") == null || ri.get("quantidade") == null) {
                        return ResponseEntity.badRequest().body("Ingrediente e quantidade são obrigatórios");
                    }
                    ReceitaIngrediente rel = new ReceitaIngrediente();
                    Long ingId = Long.valueOf(ri.get("ingredienteId").toString());
                    rel.setIngrediente(Data.buscarIngredientePorId(ingId));
                    rel.setQuantidade(ri.get("quantidade").toString());
                    rel.setObservacoes(ri.get("observacoes") != null ? ri.get("observacoes").toString() : "");
                    ingredientes.add(rel);
                }
            }
            Receita salva = Data.criarReceita(receita, ingredientes);
            return ResponseEntity.ok(salva);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao salvar receita: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        try {
            Receita receita = Data.buscarReceitaPorId(id);
            if (receita == null) {
                return ResponseEntity.notFound().build();
            }
            receita.setNome(payload.get("nome").toString());
            receita.setDescricao(payload.get("descricao") != null ? payload.get("descricao").toString() : "");
            receita.setPrecoMedio(Double.valueOf(payload.get("precoMedio").toString()));
            if (payload.get("nota") != null && !payload.get("nota").toString().isEmpty()) {
                receita.setNota(Double.valueOf(payload.get("nota").toString()));
            }
            Long tipoId = Long.valueOf(payload.get("tipoId").toString());
            Long gostoId = Long.valueOf(payload.get("gostoId").toString());
            receita.setTipo(Data.buscarTipoPorId(tipoId));
            receita.setGosto(Data.buscarGostoPorId(gostoId));

            List<Map<String, Object>> ings = (List<Map<String, Object>>) payload.get("ingredientes");
            List<ReceitaIngrediente> ingredientes = new java.util.ArrayList<>();
            if (ings != null) {
                for (Map<String, Object> ri : ings) {
                    if (ri.get("ingredienteId") == null || ri.get("quantidade") == null) {
                        return ResponseEntity.badRequest().body("Ingrediente e quantidade são obrigatórios");
                    }
                    ReceitaIngrediente rel = new ReceitaIngrediente();
                    Long ingId = Long.valueOf(ri.get("ingredienteId").toString());
                    rel.setIngrediente(Data.buscarIngredientePorId(ingId));
                    rel.setQuantidade(ri.get("quantidade").toString());
                    rel.setObservacoes(ri.get("observacoes") != null ? ri.get("observacoes").toString() : "");
                    ingredientes.add(rel);
                }
            }
            Data.atualizarReceita(id, receita, ingredientes);
            return ResponseEntity.ok(Data.buscarReceitaPorId(id));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Erro ao atualizar receita: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/selecionar")
    public ResponseEntity<?> selecionar(@PathVariable Long id, @RequestBody Map<String, Boolean> body) throws Exception {
        Data.selecionarReceita(id, body.getOrDefault("selecionada", false));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) throws Exception {
        Data.excluirReceita(id);
        return ResponseEntity.ok().build();
    }
}