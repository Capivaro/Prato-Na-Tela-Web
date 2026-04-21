package com.pratonatela.model;

public class ReceitaIngrediente {
    private Long id;
    private Receita receita;
    private Ingrediente ingrediente;
    private String quantidade;
    private String observacoes;

    public ReceitaIngrediente() {}
    public ReceitaIngrediente(Receita receita, Ingrediente ingrediente, String quantidade, String observacoes) {
        this.receita = receita; this.ingrediente = ingrediente; this.quantidade = quantidade; this.observacoes = observacoes;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Receita getReceita() { return receita; }
    public void setReceita(Receita receita) { this.receita = receita; }
    public Ingrediente getIngrediente() { return ingrediente; }
    public void setIngrediente(Ingrediente ingrediente) { this.ingrediente = ingrediente; }
    public String getQuantidade() { return quantidade; }
    public void setQuantidade(String quantidade) { this.quantidade = quantidade; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}