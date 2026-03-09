package com.ticket.eventservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String local;
    private int ingressosDisponiveis;
    private int capacidadeMaxima;

    @Version
    private Long version;

    public Evento() {
    }

    public Evento(String nome, String local, int ingressosDisponiveis) {
        this(nome, local, ingressosDisponiveis, ingressosDisponiveis);
    }

    public Evento(String nome, String local, int ingressosDisponiveis, int capacidadeMaxima) {
        this.nome = nome;
        this.local = local;
        this.ingressosDisponiveis = ingressosDisponiveis;
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getLocal() {
        return local;
    }

    public int getIngressosDisponiveis() {
        return ingressosDisponiveis;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setLocal(String local) {
        this.local = local;
    }

    public void setIngressosDisponiveis(int ingressosDisponiveis) {
        this.ingressosDisponiveis = ingressosDisponiveis;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }
}
