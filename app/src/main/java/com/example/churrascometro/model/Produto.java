package com.example.churrascometro.model;

/**
 * Produto do catálogo. O preço é por UNIDADE de venda (kg, lata, garrafa, pacote)
 * e varia entre os 3 mercados — preco[0]=mercado A, preco[1]=B, preco[2]=C.
 *
 * Para CARNES, dois atributos extras orientam o planejamento:
 *  - prioridade: ordem de preferência (1 = escolhido primeiro quando a variedade é limitada);
 *  - share: participação relativa na distribuição do peso entre os cortes selecionados.
 * Para os demais produtos esses campos ficam em 0 (não se aplicam).
 */
public class Produto {

    public static final String CAT_ACOUGUE = "Açougue";
    public static final String CAT_BEBIDAS = "Bebidas";
    public static final String CAT_ACOMPANHAMENTOS = "Acompanhamentos";
    public static final String CAT_SUPRIMENTOS = "Suprimentos";

    public final String id;
    public final String nome;
    public final String categoria;
    public final String unidade;   // ex.: "kg", "lata", "garrafa 2L", "espeto", "unidade"
    public final double[] preco;   // preço por unidade em cada mercado (índice = mercado)
    public final int prioridade;   // só para carnes; menor = preferido (0 = não se aplica)
    public final double share;     // só para carnes; participação relativa (0 = não se aplica)

    /** Construtor geral (itens que não são corte de carne). */
    public Produto(String id, String nome, String categoria, String unidade,
                   double precoA, double precoB, double precoC) {
        this(id, nome, categoria, unidade, precoA, precoB, precoC, 0, 0.0);
    }

    /** Construtor para cortes de carne, com prioridade e share. */
    public Produto(String id, String nome, String categoria, String unidade,
                   double precoA, double precoB, double precoC,
                   int prioridade, double share) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.unidade = unidade;
        this.preco = new double[]{precoA, precoB, precoC};
        this.prioridade = prioridade;
        this.share = share;
    }

    public boolean isCarne() {
        return CAT_ACOUGUE.equals(categoria);
    }
}
