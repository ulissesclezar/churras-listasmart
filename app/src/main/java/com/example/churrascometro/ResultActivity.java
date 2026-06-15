package com.example.churrascometro;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.churrascometro.model.Calculadora;
import com.example.churrascometro.model.Catalogo;
import com.example.churrascometro.model.Estabelecimento;
import com.example.churrascometro.model.ItemLista;
import com.example.churrascometro.model.ParametrosChurrasco;
import com.example.churrascometro.model.ResultadoCalculo;
import com.example.churrascometro.model.ResultadoMercado;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.NumberFormat;
import java.util.Locale;

/** Mostra a lista recomendada e a comparação dos 3 mercados. */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_ADULTOS = "adultos";
    public static final String EXTRA_CRIANCAS = "criancas";
    public static final String EXTRA_DURACAO = "duracao";
    public static final String EXTRA_TIPO = "tipo";
    public static final String EXTRA_OSSO = "osso";
    public static final String EXTRA_ALCOOL = "alcool";
    public static final String EXTRA_CERVEJA = "cerveja";
    public static final String EXTRA_REFRI = "refri";
    public static final String EXTRA_SUCO = "suco";
    public static final String EXTRA_VINHO = "vinho";

    private static final Locale BR = new Locale("pt", "BR");
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(BR);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ParametrosChurrasco p = lerParametros();
        ResultadoCalculo r = Calculadora.calcular(p);

        preencherResumo(p, r);
        montarBanner(r);
        montarLista(r);
        montarMercados(r);

        MaterialButton voltar = findViewById(R.id.btnVoltar);
        voltar.setOnClickListener(v -> finish());
    }

    private ParametrosChurrasco lerParametros() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.adultos = getIntent().getIntExtra(EXTRA_ADULTOS, 8);
        p.criancas = getIntent().getIntExtra(EXTRA_CRIANCAS, 2);
        p.duracaoHoras = getIntent().getIntExtra(EXTRA_DURACAO, 4);
        p.tipo = getIntent().getStringExtra(EXTRA_TIPO);
        if (p.tipo == null) p.tipo = "Tradicional";
        p.carneComOsso = getIntent().getBooleanExtra(EXTRA_OSSO, false);
        p.percentualAlcool = getIntent().getIntExtra(EXTRA_ALCOOL, 80);
        p.incluirCerveja = getIntent().getBooleanExtra(EXTRA_CERVEJA, true);
        p.incluirRefriAgua = getIntent().getBooleanExtra(EXTRA_REFRI, true);
        p.incluirSuco = getIntent().getBooleanExtra(EXTRA_SUCO, false);
        p.incluirVinho = getIntent().getBooleanExtra(EXTRA_VINHO, false);
        return p;
    }

    private void preencherResumo(ParametrosChurrasco p, ResultadoCalculo r) {
        String resumo = p.adultos + " adultos · " + p.criancas + " crianças · "
                + p.duracaoHoras + "h · " + p.tipo
                + (p.carneComOsso ? " · com osso" : "")
                + " · " + String.format(BR, "%.1f", r.carneTotalKg) + " kg de carne";
        ((TextView) findViewById(R.id.resumoText)).setText(resumo);
    }

    private void montarBanner(ResultadoCalculo r) {
        LinearLayout container = findViewById(R.id.bannerContainer);
        View banner = LayoutInflater.from(this).inflate(R.layout.card_banner, container, false);

        ResultadoMercado melhor = r.melhor();
        ((TextView) banner.findViewById(R.id.bannerNome))
                .setText(melhor.estabelecimento.nome);
        ((TextView) banner.findViewById(R.id.bannerDetalhe)).setText(
                moeda.format(melhor.totalProdutos) + " em produtos + "
                        + moeda.format(melhor.deslocamento) + " de deslocamento ("
                        + String.format(BR, "%.1f", melhor.estabelecimento.distanciaKm) + " km)");
        ((TextView) banner.findViewById(R.id.bannerEfetivo))
                .setText(moeda.format(melhor.custoEfetivo) + " no total");
        ((TextView) banner.findViewById(R.id.bannerExplicacao))
                .setText(montarExplicacao(r));

        container.addView(banner);
    }

    /** Texto que explica o veredito considerando preço × distância. */
    private String montarExplicacao(ResultadoCalculo r) {
        ResultadoMercado melhor = r.mercados[r.indexMelhorCustoBeneficio];
        ResultadoMercado barato = r.mercados[r.indexMaisBarato];

        if (r.indexMaisBarato == r.indexMelhorCustoBeneficio) {
            return "O " + melhor.estabelecimento.nome + " tem ao mesmo tempo o menor preço "
                    + "de produtos e o melhor custo total, mesmo considerando a distância de "
                    + String.format(BR, "%.1f", melhor.estabelecimento.distanciaKm) + " km.";
        }

        double diff = barato.custoEfetivo - melhor.custoEfetivo;
        return "O " + barato.estabelecimento.nome + " tem os produtos mais baratos ("
                + moeda.format(barato.totalProdutos) + "), mas fica a "
                + String.format(BR, "%.1f", barato.estabelecimento.distanciaKm)
                + " km. Somando o deslocamento, o custo real sobe para "
                + moeda.format(barato.custoEfetivo) + " — "
                + moeda.format(diff) + " a mais que o " + melhor.estabelecimento.nome
                + ". Comprar tudo no " + melhor.estabelecimento.nome
                + " é o melhor custo-benefício.";
    }

    private void montarLista(ResultadoCalculo r) {
        LinearLayout container = findViewById(R.id.listaContainer);
        container.setBackgroundColor(ContextCompat.getColor(this, R.color.line));
        LayoutInflater inflater = LayoutInflater.from(this);

        // Lista mostra o preço de cada item no mercado vencedor.
        int mercado = r.indexMelhorCustoBeneficio;
        ((TextView) findViewById(R.id.listaSubtitulo))
                .setText("Preços no " + r.mercados[mercado].estabelecimento.nome);

        String categoriaAtual = null;
        for (ItemLista it : r.itens) {
            if (!it.produto.categoria.equals(categoriaAtual)) {
                categoriaAtual = it.produto.categoria;
                container.addView(cabecalhoCategoria(categoriaAtual));
            }
            View row = inflater.inflate(R.layout.row_item, container, false);
            ((TextView) row.findViewById(R.id.itemNome)).setText(it.produto.nome);
            ((TextView) row.findViewById(R.id.itemQtd)).setText(it.quantidadeLabel);
            ((TextView) row.findViewById(R.id.itemPreco))
                    .setText(moeda.format(it.subtotal(mercado)));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) row.getLayoutParams();
            lp.bottomMargin = dp(1);
            row.setLayoutParams(lp);
            container.addView(row);
        }

        // Total no mercado vencedor
        View total = inflater.inflate(R.layout.row_item, container, false);
        ((TextView) total.findViewById(R.id.itemNome)).setText("Total dos produtos");
        TextView totalQtd = total.findViewById(R.id.itemQtd);
        totalQtd.setText(moeda.format(r.mercados[mercado].totalProdutos));
        totalQtd.setTextColor(ContextCompat.getColor(this, R.color.ember));
        total.findViewById(R.id.itemPreco).setVisibility(View.GONE);
        container.addView(total);
    }

    private TextView cabecalhoCategoria(String texto) {
        TextView tv = new TextView(this);
        tv.setText(texto);
        tv.setTextColor(ContextCompat.getColor(this, R.color.smart_dark));
        tv.setTextSize(15);
        tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        tv.setBackgroundColor(ContextCompat.getColor(this, R.color.cream));
        tv.setPadding(dp(8), dp(10), dp(8), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(1);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void montarMercados(ResultadoCalculo r) {
        LinearLayout container = findViewById(R.id.mercadosContainer);
        LayoutInflater inflater = LayoutInflater.from(this);

        // Ordena por custo efetivo (vencedor primeiro).
        Integer[] ordem = {0, 1, 2};
        java.util.Arrays.sort(ordem, (a, b) ->
                Double.compare(r.mercados[a].custoEfetivo, r.mercados[b].custoEfetivo));

        for (int idx : ordem) {
            ResultadoMercado m = r.mercados[idx];
            Estabelecimento e = m.estabelecimento;
            MaterialCardView card = (MaterialCardView)
                    inflater.inflate(R.layout.card_mercado, container, false);

            ((TextView) card.findViewById(R.id.mNome)).setText(e.nome);
            ((TextView) card.findViewById(R.id.mEndereco))
                    .setText(e.tipo + " · " + e.enderecoCompleto());
            ((TextView) card.findViewById(R.id.mDistancia))
                    .setText("📍 " + String.format(BR, "%.1f", e.distanciaKm)
                            + " km da sua casa");
            ((TextView) card.findViewById(R.id.mProdutos))
                    .setText(moeda.format(m.totalProdutos));
            ((TextView) card.findViewById(R.id.mDeslocamento))
                    .setText("+ " + moeda.format(m.deslocamento));
            ((TextView) card.findViewById(R.id.mEfetivo))
                    .setText(moeda.format(m.custoEfetivo));

            TextView badge = card.findViewById(R.id.mBadge);
            if (m.melhorCustoBeneficio) {
                aplicarBadge(badge, "★ MELHOR", R.color.smart);
                card.setStrokeColor(ContextCompat.getColor(this, R.color.smart));
                card.setStrokeWidth(dp(2));
            } else if (m.maisBarato) {
                aplicarBadge(badge, "MAIS BARATO", R.color.gold);
            } else if (m.maisProximo) {
                aplicarBadge(badge, "MAIS PERTO", R.color.ink);
            }

            container.addView(card);
        }
    }

    private void aplicarBadge(TextView badge, String texto, int corRes) {
        badge.setText(texto);
        badge.setBackgroundColor(ContextCompat.getColor(this, corRes));
        badge.setVisibility(View.VISIBLE);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
