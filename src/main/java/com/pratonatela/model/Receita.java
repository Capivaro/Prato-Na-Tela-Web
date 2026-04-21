package com.pratonatela.model;

import java.util.ArrayList;
import java.util.List;

public class Receita {
    private Long id;
    private String nome;
    private Tipo tipo;
    private Gosto gosto;
    private String descricao;
    private Double precoMedio;
    private Double nota;
    private Boolean ativo = true;
    private Boolean selecionada = false;
    private List<ReceitaIngrediente> ingredientes = new ArrayList<>();

    public Receita() {}
    public Receita(Long id, String nome, Tipo tipo, Gosto gosto, String descricao, Double precoMedio, Double nota) {
        this.id = id; this.nome = nome; this.tipo = tipo; this.gosto = gosto;
        this.descricao = descricao; this.precoMedio = precoMedio; this.nota = nota;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public Gosto getGosto() { return gosto; }
    public void setGosto(Gosto gosto) { this.gosto = gosto; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Double getPrecoMedio() { return precoMedio; }
    public void setPrecoMedio(Double precoMedio) { this.precoMedio = precoMedio; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public Boolean getSelecionada() { return selecionada; }
    public void setSelecionada(Boolean selecionada) { this.selecionada = selecionada; }
    public List<ReceitaIngrediente> getIngredientes() { return ingredientes; }
    public void setIngredientes(List<ReceitaIngrediente> ingredientes) { this.ingredientes = ingredientes; }
}