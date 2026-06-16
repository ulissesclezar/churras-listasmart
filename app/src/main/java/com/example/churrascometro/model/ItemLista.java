package com.example.churrascometro.model;

/** Um item da lista de compras já com a quantidade recomendada calculada. */
public class ItemLista {

    public final Produto produto;
    public final double quantidade;       // na unidade de preço do produto (kg, latas, etc.)
    public final String quantidadeLabel;  // texto pronto para exibir (ex.: "1,2 kg", "39 latas")

    public ItemLista(Produto produto, double quantidade, String quantidadeLabel) {
        this.produto = produto;
        this.quantidade = quantidade;
        this.quantidadeLabel = quantidadeLabel;
    }

    /** Preço deste item (quantidade × preço unitário) no mercado informado. */
    public double subtotal(int mercado) {
        return quantidade * produto.preco[mercado];
    }

    /** Índice do mercado com menor preço unitário para este produto. */
    public int mercadoMaisBarato() {
        int melhor = 0;
        for (int i = 1; i < produto.preco.length; i++) {
            if (produto.preco[i] < produto.preco[melhor]) melhor = i;
        }
        return melhor;
    }
}
