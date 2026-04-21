package com.pratonatela.model;

public class Gosto {
    private Long id;
    private String nome;
    private String especificacoes;
    private Double nota;
    private Boolean ativo = true;

    public Gosto() {}
    public Gosto(Long id, String nome, String especificacoes, Double nota) {
        this.id = id;
        this.nome = nome;
        this.especificacoes = especificacoes;
        this.nota = nota;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecificacoes() { return especificacoes; }
    public void setEspecificacoes(String especificacoes) { this.especificacoes = especificacoes; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}