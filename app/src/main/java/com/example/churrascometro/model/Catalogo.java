package com.example.churrascometro.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Dados FIXOS e pré-definidos do app de teste:
 *  - 1 usuário (residência) com localização fixa;
 *  - 3 mercados, cada um com localização fixa e preços diferentes.
 * Nenhuma API externa é usada.
 */
public final class Catalogo {

    private Catalogo() {}

    /** Custo de deslocamento estimado por km (combustível + tempo). */
    public static final double CUSTO_POR_KM = 1.20;

    /** Usuário de teste — origem das distâncias. */
    public static final Estabelecimento USUARIO = new Estabelecimento(
            "Sua casa", "Residência",
            "Rua das Palmeiras, 123", "Centro", "Criciúma/SC", "88801-010", 0.0);

    /** Os 3 cenários de preço/localização. */
    public static final Estabelecimento[] MERCADOS = new Estabelecimento[]{
            new Estabelecimento("Atacadão", "Atacado",
                    "Av. Centenário, 4200", "Comerciário", "Criciúma/SC", "88802-000", 1.2),
            new Estabelecimento("Assaí Atacadista", "Atacado",
                    "Rod. Gov. Jorge Lacerda, 1850", "Próspera", "Criciúma/SC", "88815-000", 3.5),
            new Estabelecimento("Mercado Líder", "Supermercado",
                    "Rua Henrique Lage, 320", "Pinheirinho", "Criciúma/SC", "88820-100", 14.0),
    };

    // ---- IDs dos produtos (usados pela Calculadora) ----
    public static final String PICANHA = "picanha";
    public static final String MAMINHA = "maminha";
    public static final String FRALDINHA = "fraldinha";
    public static final String LINGUICA = "linguica";
    public static final String CORACAO = "coracao";
    public static final String CERVEJA = "cerveja";
    public static final String REFRIGERANTE = "refrigerante";
    public static final String AGUA = "agua";
    public static final String SUCO = "suco";
    public static final String VINHO = "vinho";
    public static final String CARVAO = "carvao";
    public static final String GELO = "gelo";
    public static final String SAL = "sal";

    /**
     * Catálogo com preços por unidade em cada mercado (A, B, C).
     * Os preços variam de propósito para simular variação de mercado:
     * o Atacadão é forte em alguns itens, o Assaí em outros e o Líder nas carnes.
     */
    public static List<Produto> produtos() {
        List<Produto> p = new ArrayList<>();
        //                         id          nome                 categoria               unidade            A       B       C
        p.add(new Produto(PICANHA,      "Picanha",            Produto.CAT_ACOUGUE,     "kg",            65.00,  63.50,  62.40));
        p.add(new Produto(MAMINHA,      "Maminha",            Produto.CAT_ACOUGUE,     "kg",            46.00,  45.60,  44.90));
        p.add(new Produto(FRALDINHA,    "Fraldinha",          Produto.CAT_ACOUGUE,     "kg",            37.40,  37.50,  38.75));
        p.add(new Produto(LINGUICA,     "Linguiça",           Produto.CAT_ACOUGUE,     "kg",            24.90,  26.25,  25.00));
        p.add(new Produto(CORACAO,      "Coração de Frango",  Produto.CAT_ACOUGUE,     "kg",            27.50,  27.40,  28.75));
        p.add(new Produto(CERVEJA,      "Cerveja",            Produto.CAT_BEBIDAS,     "lata",           4.93,   4.82,   4.71));
        p.add(new Produto(REFRIGERANTE, "Refrigerante",       Produto.CAT_BEBIDAS,     "garrafa 2L",     9.50,   9.25,   9.95));
        p.add(new Produto(AGUA,         "Água",               Produto.CAT_BEBIDAS,     "garrafa 1,5L",   2.95,   3.00,   3.10));
        p.add(new Produto(SUCO,         "Suco",               Produto.CAT_BEBIDAS,     "garrafa 1,5L",   8.90,   8.50,   9.10));
        p.add(new Produto(VINHO,        "Vinho",              Produto.CAT_BEBIDAS,     "garrafa 750ml", 32.00,  30.50,  33.00));
        p.add(new Produto(CARVAO,       "Carvão",             Produto.CAT_SUPRIMENTOS, "kg",            14.75,  14.50,  14.25));
        p.add(new Produto(GELO,         "Gelo",               Produto.CAT_SUPRIMENTOS, "kg",             9.80,   9.60,   9.80));
        p.add(new Produto(SAL,          "Sal Grosso",         Produto.CAT_SUPRIMENTOS, "pacote",         7.90,   7.50,   8.00));
        return p;
    }
}
