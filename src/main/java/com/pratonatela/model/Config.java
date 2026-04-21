package com.pratonatela.model;

public class Config {
    private Long id = 1L;
    private Double saldo = 0.0;

    public Config() {}
    public Config(Double saldo) { this.saldo = saldo; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Double getSaldo() { return saldo; }
    public void setSaldo(Double saldo) { this.saldo = saldo; }
}