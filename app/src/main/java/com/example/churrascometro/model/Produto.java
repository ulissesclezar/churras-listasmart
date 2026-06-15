package com.example.churrascometro.model;

/**
 * Produto do catálogo. O preço é por UNIDADE de venda (kg, lata, garrafa, pacote)
 * e varia entre os 3 mercados — preco[0]=mercado A, preco[1]=B, preco[2]=C.
 */
public class Produto {

    public static final String CAT_ACOUGUE = "Açougue";
    public static final String CAT_BEBIDAS = "Bebidas";
    public static final String CAT_SUPRIMENTOS = "Suprimentos";

    public final String id;
    public final String nome;
    public final String categoria;
    public final String unidade;   // ex.: "kg", "lata", "garrafa 2L", "pacote"
    public final double[] preco;   // preço por unidade em cada mercado (índice = mercado)

    public Produto(String id, String nome, String categoria, String unidade,
                   double precoA, double precoB, double precoC) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.unidade = unidade;
        this.preco = new double[]{precoA, precoB, precoC};
    }
}
