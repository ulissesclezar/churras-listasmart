package com.example.churrascometro.model;

/** Totais de um mercado para a lista calculada. */
public class ResultadoMercado {

    public final Estabelecimento estabelecimento;
    public double totalProdutos;   // soma dos itens
    public double deslocamento;    // ida e volta × custo/km
    public double custoEfetivo;    // produtos + deslocamento

    public boolean melhorCustoBeneficio; // menor custo efetivo
    public boolean maisBarato;            // menor total de produtos
    public boolean maisProximo;           // menor distância

    public ResultadoMercado(Estabelecimento estabelecimento) {
        this.estabelecimento = estabelecimento;
    }
}
