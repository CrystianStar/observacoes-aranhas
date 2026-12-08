package br.com.crystian.observacoes_aranhas.observacao;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Observacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeCientifico;
    private String municipio;
    private LocalDate dataObservacao;
    private int quantidade;

    protected Observacao() {
    }

    public Observacao(String nomeCientifico, String municipio,
                      LocalDate dataObservacao, int quantidade) {
        this.nomeCientifico = nomeCientifico;
        this.municipio = municipio;
        this.dataObservacao = dataObservacao;
        this.quantidade = quantidade;
    }
    public Long getId() {
        return id;
    }

    public String getNomeCientifico() {
        return nomeCientifico;
    }

    public String getMunicipio() {
        return municipio;
    }

    public LocalDate getDataObservacao() {
        return dataObservacao;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void atualizar(DadosObservacao dados) {
        this.nomeCientifico = dados.nomeCientifico();
        this.municipio = dados.municipio();
        this.dataObservacao = dados.dataObservacao();
        this.quantidade = dados.quantidade();
    }
}