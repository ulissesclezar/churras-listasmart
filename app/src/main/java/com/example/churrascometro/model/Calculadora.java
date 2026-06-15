package com.example.churrascometro.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Coração do Churrascômetro: a partir dos parâmetros, calcula a quantidade
 * recomendada de cada item e monta a comparação entre os 3 mercados.
 *
 * As fórmulas são heurísticas de planejamento de churrasco (g/pessoa, latas/hora,
 * etc.), ajustadas por duração, tipo do churrasco e preferências.
 */
public final class Calculadora {

    private Calculadora() {}

    private static final Locale BR = new Locale("pt", "BR");

    public static ResultadoCalculo calcular(ParametrosChurrasco p) {
        List<Produto> catalogo = Catalogo.produtos();
        Map<String, Produto> porId = new LinkedHashMap<>();
        for (Produto pr : catalogo) porId.put(pr.id, pr);

        // ---------- Fatores de ajuste ----------
        double fatorDuracao = Math.max(0.5, p.duracaoHoras / 4.0); // referência: 4h
        double fatorTipo;
        switch (p.tipo) {
            case "Premium":   fatorTipo = 1.15; break;
            case "Econômico": fatorTipo = 0.85; break;
            case "Completo (com acompanhamentos)":
            case "Completo": fatorTipo = 1.05; break;
            default:          fatorTipo = 1.00; break; // Tradicional
        }

        // ---------- Carnes ----------
        // ~400 g por adulto e ~200 g por criança na referência (4h, tradicional).
        double carneBaseG = p.adultos * 400.0 + p.criancas * 200.0;
        double fatorOsso = p.carneComOsso ? 1.25 : 1.0; // osso adiciona peso "não comível"
        double carneTotalKg = (carneBaseG * fatorDuracao * fatorTipo * fatorOsso) / 1000.0;

        // Distribuição entre os cortes (somatório = 1.0)
        Map<String, Double> qtd = new LinkedHashMap<>();
        qtd.put(Catalogo.PICANHA,   arred1(carneTotalKg * 0.28));
        qtd.put(Catalogo.FRALDINHA, arred1(carneTotalKg * 0.22));
        qtd.put(Catalogo.MAMINHA,   arred1(carneTotalKg * 0.20));
        qtd.put(Catalogo.LINGUICA,  arred1(carneTotalKg * 0.20));
        qtd.put(Catalogo.CORACAO,   arred1(carneTotalKg * 0.10));

        // ---------- Bebidas ----------
        double bebedores = p.adultos * (p.percentualAlcool / 100.0);
        double naoBebedores = (p.adultos - bebedores) + p.criancas;

        if (p.incluirCerveja && bebedores > 0) {
            // ~1,5 lata por bebedor por hora
            int latas = (int) Math.ceil(bebedores * p.duracaoHoras * 1.5);
            qtd.put(Catalogo.CERVEJA, (double) latas);
        }
        if (p.incluirRefriAgua) {
            // Refrigerante: ~0,5 L por não-bebedor por hora → garrafas de 2 L
            double refriL = naoBebedores * p.duracaoHoras * 0.5;
            int garrafasRefri = (int) Math.ceil(refriL / 2.0);
            if (garrafasRefri > 0) qtd.put(Catalogo.REFRIGERANTE, (double) garrafasRefri);

            // Água: ~0,25 L por pessoa por hora → garrafas de 1,5 L
            double aguaL = (p.adultos + p.criancas) * p.duracaoHoras * 0.25;
            int garrafasAgua = (int) Math.ceil(aguaL / 1.5);
            if (garrafasAgua > 0) qtd.put(Catalogo.AGUA, (double) garrafasAgua);
        }
        if (p.incluirSuco) {
            // Suco: crianças + parte dos adultos → garrafas de 1,5 L
            double sucoL = (p.criancas * 0.5 + p.adultos * 0.15) * p.duracaoHoras * 0.4;
            int garrafasSuco = (int) Math.ceil(sucoL / 1.5);
            if (garrafasSuco > 0) qtd.put(Catalogo.SUCO, (double) garrafasSuco);
        }
        if (p.incluirVinho && bebedores > 0) {
            // Vinho: ~120 ml por bebedor por hora (parcela) → garrafas de 750 ml
            double vinhoL = bebedores * p.duracaoHoras * 0.06;
            int garrafasVinho = (int) Math.ceil(vinhoL / 0.75);
            if (garrafasVinho > 0) qtd.put(Catalogo.VINHO, (double) garrafasVinho);
        }

        // ---------- Suprimentos ----------
        // Carvão: ~0,8 kg por kg de carne, mínimo 2 kg
        double carvaoKg = Math.max(2.0, arredMeio(carneTotalKg * 0.8));
        qtd.put(Catalogo.CARVAO, carvaoKg);

        // Gelo: proporcional ao volume de bebidas, mínimo 2 kg
        double unidadesBebida =
                getOr(qtd, Catalogo.CERVEJA) * 0.10
              + getOr(qtd, Catalogo.REFRIGERANTE) * 0.60
              + getOr(qtd, Catalogo.AGUA) * 0.40
              + getOr(qtd, Catalogo.SUCO) * 0.40
              + getOr(qtd, Catalogo.VINHO) * 0.50;
        double geloKg = Math.max(2.0, arredMeio(unidadesBebida));
        qtd.put(Catalogo.GELO, geloKg);

        // Sal grosso: 1 pacote a cada 5 kg de carne, mínimo 1
        int salPacotes = Math.max(1, (int) Math.ceil(carneTotalKg / 5.0));
        qtd.put(Catalogo.SAL, (double) salPacotes);

        // ---------- Monta a lista (na ordem do catálogo) ----------
        List<ItemLista> itens = new ArrayList<>();
        for (Produto pr : catalogo) {
            Double q = qtd.get(pr.id);
            if (q == null || q <= 0) continue;
            itens.add(new ItemLista(pr, q, rotuloQuantidade(pr, q)));
        }

        // ---------- Comparação dos mercados ----------
        ResultadoCalculo res = new ResultadoCalculo();
        res.itens = itens;
        res.carneTotalKg = carneTotalKg;

        int n = Catalogo.MERCADOS.length;
        ResultadoMercado[] mercados = new ResultadoMercado[n];
        for (int i = 0; i < n; i++) {
            ResultadoMercado rm = new ResultadoMercado(Catalogo.MERCADOS[i]);
            double total = 0;
            for (ItemLista it : itens) total += it.subtotal(i);
            rm.totalProdutos = total;
            rm.deslocamento = Catalogo.MERCADOS[i].distanciaKm * 2 * Catalogo.CUSTO_POR_KM;
            rm.custoEfetivo = rm.totalProdutos + rm.deslocamento;
            mercados[i] = rm;
        }
        res.mercados = mercados;

        // Índices vencedores
        int idxCB = 0, idxBarato = 0, idxProx = 0;
        for (int i = 1; i < n; i++) {
            if (mercados[i].custoEfetivo < mercados[idxCB].custoEfetivo) idxCB = i;
            if (mercados[i].totalProdutos < mercados[idxBarato].totalProdutos) idxBarato = i;
            if (mercados[i].estabelecimento.distanciaKm
                    < mercados[idxProx].estabelecimento.distanciaKm) idxProx = i;
        }
        res.indexMelhorCustoBeneficio = idxCB;
        res.indexMaisBarato = idxBarato;
        res.indexMaisProximo = idxProx;
        mercados[idxCB].melhorCustoBeneficio = true;
        mercados[idxBarato].maisBarato = true;
        mercados[idxProx].maisProximo = true;

        return res;
    }

    // ---------- Helpers ----------

    private static double getOr(Map<String, Double> m, String k) {
        Double v = m.get(k);
        return v == null ? 0 : v;
    }

    /** Arredonda para 0,1. */
    private static double arred1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    /** Arredonda para o 0,5 mais próximo. */
    private static double arredMeio(double v) {
        return Math.round(v * 2.0) / 2.0;
    }

    /** Texto da quantidade conforme a unidade do produto. */
    private static String rotuloQuantidade(Produto pr, double q) {
        switch (pr.unidade) {
            case "kg":
                return String.format(BR, "%.1f kg", q);
            case "lata":
                return ((int) q) + (q == 1 ? " lata" : " latas");
            case "pacote":
                return ((int) q) + (q == 1 ? " pacote" : " pacotes");
            default: // garrafas
                int n = (int) q;
                return n + (n == 1 ? " garrafa " : " garrafas ") + unidadeGarrafa(pr.unidade);
        }
    }

    private static String unidadeGarrafa(String unidade) {
        // unidade vem como "garrafa 2L" / "garrafa 1,5L" / "garrafa 750ml"
        int sp = unidade.indexOf(' ');
        return sp >= 0 ? unidade.substring(sp + 1) : unidade;
    }
}
