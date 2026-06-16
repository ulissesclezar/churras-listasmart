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
 * Princípios da lógica:
 *  - quantidades realistas (carne em passos de 0,5 kg, sem porções "fantasma");
 *  - variedade proporcional ao tamanho do churrasco (pouca carne → poucos cortes);
 *  - preferências do usuário orientam QUAIS cortes entram, sem estourar a variedade;
 *  - acompanhamentos e bebidas conforme as escolhas, evitando desperdício.
 */
public final class Calculadora {

    private Calculadora() {}

    private static final Locale BR = new Locale("pt", "BR");
    private static final double PASSO_CARNE = 0.5; // compra-se carne em frações de 0,5 kg

    public static ResultadoCalculo calcular(ParametrosChurrasco p) {
        List<Produto> catalogo = Catalogo.produtos();

        // ---------- Fatores de ajuste ----------
        double fatorDuracao = Math.max(0.6, Math.min(1.8, p.duracaoHoras / 4.0)); // ref.: 4h
        double fatorTipo;
        switch (p.tipo == null ? "" : p.tipo) {
            case "Premium":   fatorTipo = 1.15; break;
            case "Econômico": fatorTipo = 0.85; break;
            default:
                fatorTipo = p.tipoCompleto() ? 1.05 : 1.00; // Completo ou Tradicional
                break;
        }

        // ---------- Carne total ----------
        // ~400 g por adulto e ~200 g por criança na referência (4h, tradicional).
        // No "Completo" há acompanhamentos, então pede-se um pouco menos de carne pura.
        double carneBaseG = p.adultos * 400.0 + p.criancas * 200.0;
        double fatorOsso = p.carneComOsso ? 1.25 : 1.0; // osso adiciona peso "não comível"
        double fatorAcomp = (p.tipoCompleto() || p.incluirAcompanhamentos) ? 0.88 : 1.0;
        double carneTotalKg = (carneBaseG * fatorDuracao * fatorTipo * fatorOsso * fatorAcomp) / 1000.0;

        Map<String, Double> qtd = new LinkedHashMap<>();

        // ---------- Distribuição inteligente dos cortes ----------
        Map<String, Double> cortes = distribuirCortes(p, carneTotalKg);
        qtd.putAll(cortes);

        // ---------- Bebidas ----------
        double bebedores = p.adultos * (p.percentualAlcool / 100.0);
        double naoBebedores = (p.adultos - bebedores) + p.criancas;

        if (p.incluirCerveja && bebedores > 0) {
            int latas = (int) Math.ceil(bebedores * p.duracaoHoras * 1.5); // ~1,5 lata/bebedor/hora
            qtd.put(Catalogo.CERVEJA, (double) latas);
        }
        if (p.incluirRefriAgua) {
            double refriL = naoBebedores * p.duracaoHoras * 0.5;            // ~0,5 L/pessoa/hora
            int garrafasRefri = (int) Math.ceil(refriL / 2.0);
            if (garrafasRefri > 0) qtd.put(Catalogo.REFRIGERANTE, (double) garrafasRefri);

            double aguaL = (p.adultos + p.criancas) * p.duracaoHoras * 0.25; // ~0,25 L/pessoa/hora
            int garrafasAgua = (int) Math.ceil(aguaL / 1.5);
            if (garrafasAgua > 0) qtd.put(Catalogo.AGUA, (double) garrafasAgua);
        }
        if (p.incluirSuco) {
            double sucoL = (p.criancas * 0.5 + p.adultos * 0.15) * p.duracaoHoras * 0.4;
            int garrafasSuco = (int) Math.ceil(sucoL / 1.5);
            if (garrafasSuco > 0) qtd.put(Catalogo.SUCO, (double) garrafasSuco);
        }
        if (p.incluirVinho && bebedores > 0) {
            double vinhoL = bebedores * p.duracaoHoras * 0.06;
            int garrafasVinho = (int) Math.ceil(vinhoL / 0.75);
            if (garrafasVinho > 0) qtd.put(Catalogo.VINHO, (double) garrafasVinho);
        }

        // ---------- Acompanhamentos ----------
        if (p.tipoCompleto() || p.incluirAcompanhamentos) {
            int pessoas = p.adultos + p.criancas;
            int paoAlho = (int) Math.ceil(p.adultos * 0.8 + p.criancas * 0.5);
            if (paoAlho > 0) qtd.put(Catalogo.PAO_ALHO, (double) paoAlho);

            int queijo = (int) Math.ceil(p.adultos * 0.6);
            if (queijo > 0) qtd.put(Catalogo.QUEIJO_COALHO, (double) queijo);

            int farofa = Math.max(1, (int) Math.ceil(pessoas / 6.0)); // 1 pacote ~6 pessoas
            qtd.put(Catalogo.FAROFA, (double) farofa);

            double vinagreteKg = Math.max(0.5, arredMeio(pessoas * 0.08));
            qtd.put(Catalogo.VINAGRETE, vinagreteKg);
        }

        // ---------- Suprimentos ----------
        double carvaoKg = Math.max(2.0, arredMeio(carneTotalKg * 0.8)); // ~0,8 kg/kg de carne
        qtd.put(Catalogo.CARVAO, carvaoKg);

        double unidadesBebida =
                getOr(qtd, Catalogo.CERVEJA) * 0.10
              + getOr(qtd, Catalogo.REFRIGERANTE) * 0.60
              + getOr(qtd, Catalogo.AGUA) * 0.40
              + getOr(qtd, Catalogo.SUCO) * 0.40
              + getOr(qtd, Catalogo.VINHO) * 0.50;
        double geloKg = Math.max(2.0, arredMeio(unidadesBebida));
        qtd.put(Catalogo.GELO, geloKg);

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
        res.carneTotalKg = somaCortes(cortes); // peso realmente alocado (já arredondado)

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

    // =====================================================================
    //  Seleção de variedade + distribuição realista dos cortes de carne
    // =====================================================================

    /**
     * Escolhe quais cortes entram e reparte o peso entre eles.
     * Regras: variedade limitada pela quantidade; preferências do usuário priorizadas;
     * mínimo de 0,5 kg por corte; soma alinhada ao total (passos de 0,5 kg).
     */
    private static Map<String, Double> distribuirCortes(ParametrosChurrasco p, double carneTotalKg) {
        List<Produto> todos = Catalogo.cortes(); // já em ordem de prioridade

        boolean manual = p.cortesManuais
                || (p.cortesPreferidos != null && !p.cortesPreferidos.isEmpty());

        List<Produto> selecionados = new ArrayList<>();
        if (manual) {
            // Curadoria do usuário: usa EXATAMENTE os escolhidos (sem limite de variedade).
            if (p.cortesPreferidos != null) {
                for (Produto c : todos) if (p.cortesPreferidos.contains(c.id)) selecionados.add(c);
            }
        } else {
            // Sugestão automática: limita a variedade conforme a quantidade.
            int n = Math.min(maxCortesPorQuantidade(carneTotalKg), todos.size());
            selecionados = new ArrayList<>(todos.subList(0, n));
        }
        return repartirPeso(selecionados, carneTotalKg);
    }

    /** Cortes que o modo automático sugeriria para uma dada quantidade (ids). */
    public static List<String> cortesSugeridos(ParametrosChurrasco p) {
        ParametrosChurrasco auto = new ParametrosChurrasco();
        auto.adultos = p.adultos;
        auto.criancas = p.criancas;
        auto.duracaoHoras = p.duracaoHoras;
        auto.tipo = p.tipo;
        auto.carneComOsso = p.carneComOsso;
        auto.incluirAcompanhamentos = p.incluirAcompanhamentos;
        // automático: sem cortes manuais nem preferidos
        ResultadoCalculo r = calcular(auto);
        List<String> ids = new ArrayList<>();
        for (ItemLista it : r.itens) if (it.produto.isCarne()) ids.add(it.produto.id);
        return ids;
    }

    /** Limita a variedade de cortes conforme o peso total de carne. */
    static int maxCortesPorQuantidade(double carneTotalKg) {
        if (carneTotalKg < 1.5) return 1;
        if (carneTotalKg < 3.0) return 2;
        if (carneTotalKg < 5.0) return 3;
        if (carneTotalKg < 8.0) return 4;
        if (carneTotalKg < 12.0) return 5;
        return 6;
    }

    /**
     * Reparte {@code totalKg} entre os cortes em unidades de 0,5 kg, pelo método do
     * maior resto, garantindo no mínimo 0,5 kg por corte e soma = total arredondado.
     */
    private static Map<String, Double> repartirPeso(List<Produto> sel, double totalKg) {
        Map<String, Double> out = new LinkedHashMap<>();
        int k = sel.size();
        if (k == 0) return out;

        int totalUnidades = Math.max(k, (int) Math.round(totalKg / PASSO_CARNE));

        double somaShare = 0;
        for (Produto c : sel) somaShare += c.share > 0 ? c.share : 1.0;

        double[] ideal = new double[k];
        int[] unidades = new int[k];
        int alocadas = 0;
        for (int i = 0; i < k; i++) {
            double sh = sel.get(i).share > 0 ? sel.get(i).share : 1.0;
            ideal[i] = sh / somaShare * totalUnidades;
            unidades[i] = Math.max(1, (int) Math.floor(ideal[i])); // mínimo 0,5 kg por corte
            alocadas += unidades[i];
        }

        // Se o mínimo de 1 unidade estourou o total, remove de quem tem mais (menos prioritário).
        while (alocadas > totalUnidades) {
            int idx = -1;
            for (int i = k - 1; i >= 0; i--) {
                if (unidades[i] > 1 && (idx == -1 || unidades[i] > unidades[idx])) idx = i;
            }
            if (idx == -1) break;
            unidades[idx]--;
            alocadas--;
        }
        // Distribui as unidades restantes para os maiores restos fracionários.
        while (alocadas < totalUnidades) {
            int idx = 0;
            double melhorResto = -1;
            for (int i = 0; i < k; i++) {
                double resto = ideal[i] - Math.floor(ideal[i]);
                if (resto > melhorResto) { melhorResto = resto; idx = i; }
            }
            unidades[idx]++;
            alocadas++;
            ideal[idx] = Math.floor(ideal[idx]); // zera o resto para não repetir o mesmo corte
        }

        for (int i = 0; i < k; i++) out.put(sel.get(i).id, unidades[i] * PASSO_CARNE);
        return out;
    }

    private static double somaCortes(Map<String, Double> cortes) {
        double s = 0;
        for (double v : cortes.values()) s += v;
        return s;
    }

    // ---------- Helpers ----------

    private static double getOr(Map<String, Double> m, String k) {
        Double v = m.get(k);
        return v == null ? 0 : v;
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
            case "espeto":
                return ((int) q) + (q == 1 ? " espeto" : " espetos");
            case "unidade":
                return ((int) q) + (q == 1 ? " unidade" : " unidades");
            default: // garrafas
                int n = (int) q;
                return n + (n == 1 ? " garrafa " : " garrafas ") + unidadeGarrafa(pr.unidade);
        }
    }

    private static String unidadeGarrafa(String unidade) {
        int sp = unidade.indexOf(' ');
        return sp >= 0 ? unidade.substring(sp + 1) : unidade;
    }
}
