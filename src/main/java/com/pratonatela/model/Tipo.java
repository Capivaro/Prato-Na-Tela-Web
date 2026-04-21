package com.pratonatela.model;

public class Tipo {
    private Long id;
    private String nome;
    private String descricao;
    private Double nota;
    private Boolean ativo = true;

    public Tipo() {}
    public Tipo(Long id, String nome, String descricao, Double nota) {
        this.id = id; this.nome = nome; this.descricao = descricao; this.nota = nota;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}