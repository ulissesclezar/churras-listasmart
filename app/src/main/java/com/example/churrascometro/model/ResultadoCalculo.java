package com.example.churrascometro.model;

import java.util.List;

/** Resultado completo: lista recomendada + comparação dos 3 mercados. */
public class ResultadoCalculo {

    public List<ItemLista> itens;
    public ResultadoMercado[] mercados;

    public double carneTotalKg;

    public int indexMelhorCustoBeneficio;
    public int indexMaisBarato;
    public int indexMaisProximo;

    public ResultadoMercado melhor() {
        return mercados[indexMelhorCustoBeneficio];
    }
}
