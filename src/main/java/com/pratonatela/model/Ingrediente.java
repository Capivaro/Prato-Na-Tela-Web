package com.pratonatela.model;

public class Ingrediente {
    private Long id;
    private String nome;
    private Gosto gosto;
    private Double desconto;
    private String descricao;
    private Double precoMedio;
    private Double nota;
    private Boolean ativo = true;

    public Ingrediente() {}
    public Ingrediente(Long id, String nome, Gosto gosto, Double desconto, String descricao, Double precoMedio, Double nota) {
        this.id = id; this.nome = nome; this.gosto = gosto; this.desconto = desconto;
        this.descricao = descricao; this.precoMedio = precoMedio; this.nota = nota;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Gosto getGosto() { return gosto; }
    public void setGosto(Gosto gosto) { this.gosto = gosto; }
    public Double getDesconto() { return desconto; }
    public void setDesconto(Double desconto) { this.desconto = desconto; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Double getPrecoMedio() { return precoMedio; }
    public void setPrecoMedio(Double precoMedio) { this.precoMedio = precoMedio; }
    public Double getNota() { return nota; }
    public void setNota(Double nota) { this.nota = nota; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}