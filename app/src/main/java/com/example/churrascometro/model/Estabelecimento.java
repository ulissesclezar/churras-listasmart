package com.example.churrascometro.model;

/**
 * Um estabelecimento com localização FIXA e pré-definida (sem geolocalização real).
 * Usado tanto para os 3 mercados quanto para a residência do usuário de teste.
 */
public class Estabelecimento {

    public final String nome;
    public final String tipo;       // ex.: Atacado, Supermercado, Açougue, Residência
    public final String endereco;   // logradouro + número
    public final String bairro;
    public final String cidade;     // "Cidade/UF"
    public final String cep;
    public final double distanciaKm; // distância fixa a partir da casa do usuário

    public Estabelecimento(String nome, String tipo, String endereco, String bairro,
                           String cidade, String cep, double distanciaKm) {
        this.nome = nome;
        this.tipo = tipo;
        this.endereco = endereco;
        this.bairro = bairro;
        this.cidade = cidade;
        this.cep = cep;
        this.distanciaKm = distanciaKm;
    }

    /** Endereço em uma linha, para exibição. */
    public String enderecoCompleto() {
        return endereco + " — " + bairro + ", " + cidade + " — CEP " + cep;
    }
}
