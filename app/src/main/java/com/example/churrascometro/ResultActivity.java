package com.example.churrascometro;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.content.Intent;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.churrascometro.data.Repositorio;
import com.example.churrascometro.data.Sessao;
import com.example.churrascometro.model.Calculadora;
import com.example.churrascometro.model.Catalogo;
import com.example.churrascometro.model.Churrasco;
import com.example.churrascometro.model.Estabelecimento;
import com.example.churrascometro.model.ItemLista;
import com.example.churrascometro.model.ParametrosChurrasco;
import com.example.churrascometro.model.Produto;
import com.example.churrascometro.model.ResultadoCalculo;
import com.example.churrascometro.model.ResultadoMercado;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/**
 * Mostra a lista de compras e permite CURAR os cortes direto na lista
 * (remover na própria linha / adicionar pela lista "Adicionar cortes"),
 * com recálculo automático de quantidades e preços.
 */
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
    public static final String EXTRA_ACOMPANHAMENTOS = "acompanhamentos";
    public static final String EXTRA_CHURRASCO_ID = "res_churrasco_id";
    public static final String EXTRA_NOME = "res_nome";
    public static final String EXTRA_CORTES = "res_cortes";
    public static final String EXTRA_CORTES_MANUAIS = "res_cortes_manuais";

    private static final Locale BR = new Locale("pt", "BR");
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(BR);

    private final ParametrosChurrasco params = new ParametrosChurrasco();
    private Repositorio repo;
    private long editId = -1;   // -1 = churrasco novo
    private String nome = null; // título do churrasco (definido ao salvar)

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

        repo = new Repositorio(this);
        lerParametros();

        editId = getIntent().getLongExtra(EXTRA_CHURRASCO_ID, -1);
        nome = getIntent().getStringExtra(EXTRA_NOME);

        String cortesCsv = getIntent().getStringExtra(EXTRA_CORTES);
        boolean manuais = getIntent().getBooleanExtra(EXTRA_CORTES_MANUAIS, false);
        if (editId > 0 && cortesCsv != null) {
            // Edição: restaura a curadoria de cortes salva.
            params.cortesPreferidos = Churrasco.cortesDeCsv(cortesCsv);
            params.cortesManuais = manuais || !params.cortesPreferidos.isEmpty();
        } else {
            // Novo: parte da sugestão automática e entra em modo curadoria.
            params.cortesPreferidos = new HashSet<>(Calculadora.cortesSugeridos(params));
            params.cortesManuais = true;
        }

        ((MaterialButton) findViewById(R.id.btnSalvar)).setOnClickListener(v -> salvar());
        ((MaterialButton) findViewById(R.id.btnVoltar)).setOnClickListener(v -> finish());

        recalcular();
    }

    private void lerParametros() {
        params.adultos = getIntent().getIntExtra(EXTRA_ADULTOS, 8);
        params.criancas = getIntent().getIntExtra(EXTRA_CRIANCAS, 2);
        params.duracaoHoras = getIntent().getIntExtra(EXTRA_DURACAO, 4);
        params.tipo = getIntent().getStringExtra(EXTRA_TIPO);
        if (params.tipo == null) params.tipo = "Tradicional";
        params.carneComOsso = getIntent().getBooleanExtra(EXTRA_OSSO, false);
        params.percentualAlcool = getIntent().getIntExtra(EXTRA_ALCOOL, 80);
        params.incluirCerveja = getIntent().getBooleanExtra(EXTRA_CERVEJA, true);
        params.incluirRefriAgua = getIntent().getBooleanExtra(EXTRA_REFRI, true);
        params.incluirSuco = getIntent().getBooleanExtra(EXTRA_SUCO, false);
        params.incluirVinho = getIntent().getBooleanExtra(EXTRA_VINHO, false);
        params.incluirAcompanhamentos = getIntent().getBooleanExtra(EXTRA_ACOMPANHAMENTOS, false);
    }

    /** Recalcula tudo e redesenha as seções dinâmicas. */
    private void recalcular() {
        ResultadoCalculo r = Calculadora.calcular(params);
        preencherResumo(r);
        montarBanner(r);
        montarLista(r);
        montarMercados(r);
    }

    private void preencherResumo(ResultadoCalculo r) {
        String resumo = params.adultos + " adultos · " + params.criancas + " crianças · "
                + params.duracaoHoras + "h · " + params.tipo
                + (params.carneComOsso ? " · com osso" : "")
                + " · " + String.format(BR, "%.1f", r.carneTotalKg) + " kg de carne";
        ((TextView) findViewById(R.id.resumoText)).setText(resumo);
    }

    private void montarBanner(ResultadoCalculo r) {
        LinearLayout container = findViewById(R.id.bannerContainer);
        container.removeAllViews();
        View banner = LayoutInflater.from(this).inflate(R.layout.card_banner, container, false);

        ResultadoMercado melhor = r.melhor();
        ((TextView) banner.findViewById(R.id.bannerNome)).setText(melhor.estabelecimento.nome);
        ((TextView) banner.findViewById(R.id.bannerDetalhe)).setText(
                moeda.format(melhor.totalProdutos) + " em produtos + "
                        + moeda.format(melhor.deslocamento) + " de deslocamento ("
                        + String.format(BR, "%.1f", melhor.estabelecimento.distanciaKm) + " km)");
        ((TextView) banner.findViewById(R.id.bannerEfetivo))
                .setText(moeda.format(melhor.custoEfetivo) + " no total");
        ((TextView) banner.findViewById(R.id.bannerExplicacao)).setText(montarExplicacao(r));

        container.addView(banner);
    }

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
        container.removeAllViews();
        container.setBackgroundColor(ContextCompat.getColor(this, R.color.line));
        LayoutInflater inflater = LayoutInflater.from(this);

        final int mercado = r.indexMelhorCustoBeneficio;
        ((TextView) findViewById(R.id.listaSubtitulo))
                .setText("Preços no " + r.mercados[mercado].estabelecimento.nome);

        // Separa carnes (editáveis) dos demais itens.
        List<ItemLista> carnes = new ArrayList<>();
        List<ItemLista> outros = new ArrayList<>();
        for (ItemLista it : r.itens) {
            if (it.produto.isCarne()) carnes.add(it); else outros.add(it);
        }

        // --- Açougue: remover na linha + chips para adicionar (curadoria num lugar só) ---
        container.addView(cabecalhoCategoria("Açougue"));
        for (ItemLista it : carnes) {
            container.addView(linhaItem(inflater, container, it, mercado, true));
        }
        container.addView(blocoAdicionarCortes(mercado));

        // --- Demais categorias (não editáveis) ---
        String categoriaAtual = null;
        for (ItemLista it : outros) {
            if (!it.produto.categoria.equals(categoriaAtual)) {
                categoriaAtual = it.produto.categoria;
                container.addView(cabecalhoCategoria(categoriaAtual));
            }
            container.addView(linhaItem(inflater, container, it, mercado, false));
        }

        // --- Total ---
        View total = inflater.inflate(R.layout.row_item, container, false);
        ((TextView) total.findViewById(R.id.itemNome)).setText("Total dos produtos");
        TextView totalQtd = total.findViewById(R.id.itemQtd);
        totalQtd.setText(moeda.format(r.mercados[mercado].totalProdutos));
        totalQtd.setTextColor(ContextCompat.getColor(this, R.color.ember));
        total.findViewById(R.id.itemPreco).setVisibility(View.GONE);
        container.addView(total);
    }

    /** Uma linha da lista; cortes de carne ganham o botão de remover. */
    private View linhaItem(LayoutInflater inflater, ViewGroup parent,
                           ItemLista it, int mercado, boolean removivel) {
        View row = inflater.inflate(R.layout.row_item, parent, false);
        ((TextView) row.findViewById(R.id.itemNome)).setText(it.produto.nome);
        ((TextView) row.findViewById(R.id.itemQtd)).setText(it.quantidadeLabel);
        ((TextView) row.findViewById(R.id.itemPreco)).setText(moeda.format(it.subtotal(mercado)));

        if (removivel) {
            final String id = it.produto.id;
            ImageButton acao = row.findViewById(R.id.itemAcao);
            acao.setVisibility(View.VISIBLE);
            acao.setOnClickListener(v -> {
                params.cortesPreferidos.remove(id);
                recalcular();
            });
        }

        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) row.getLayoutParams();
        lp.bottomMargin = dp(1);
        row.setLayoutParams(lp);
        return row;
    }

    /** Chips compactos dos cortes fora da lista — tocar adiciona (e recalcula). */
    private View blocoAdicionarCortes(int mercado) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(ContextCompat.getColor(this, R.color.card));
        box.setPadding(dp(12), dp(10), dp(12), dp(12));

        TextView label = new TextView(this);
        label.setTextColor(ContextCompat.getColor(this, R.color.ink_soft));
        label.setTextSize(12);
        box.addView(label);

        ChipGroup grupo = new ChipGroup(this);
        grupo.setChipSpacingVertical(dp(2));
        boolean algum = false;
        for (Produto corte : Catalogo.cortes()) {
            if (params.cortesPreferidos.contains(corte.id)) continue;
            Chip chip = new Chip(this);
            chip.setText(corte.nome + "  " + moeda.format(corte.preco[mercado]) + "/kg");
            chip.setCheckable(false);
            chip.setChipIconResource(R.drawable.ic_add);
            chip.setChipIconVisible(true);
            chip.setChipIconTint(ContextCompat.getColorStateList(this, R.color.smart_dark));
            final String id = corte.id;
            chip.setOnClickListener(v -> {
                params.cortesPreferidos.add(id);
                recalcular();
            });
            grupo.addView(chip);
            algum = true;
        }

        if (algum) {
            label.setText("➕ Adicionar corte");
            box.addView(grupo);
        } else {
            label.setText("Todos os cortes já estão na lista 👍");
        }

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(1);
        box.setLayoutParams(lp);
        return box;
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
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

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
                    .setText("📍 " + String.format(BR, "%.1f", e.distanciaKm) + " km da sua casa");
            ((TextView) card.findViewById(R.id.mProdutos)).setText(moeda.format(m.totalProdutos));
            ((TextView) card.findViewById(R.id.mDeslocamento))
                    .setText("+ " + moeda.format(m.deslocamento));
            ((TextView) card.findViewById(R.id.mEfetivo)).setText(moeda.format(m.custoEfetivo));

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

    // ===================== Salvar / atualizar =====================

    private void salvar() {
        long uid = Sessao.usuarioLogado(this);
        if (uid == -1) { finish(); return; }
        if (nome == null || nome.trim().isEmpty()) {
            pedirNome(uid);
        } else {
            persistir(uid, nome.trim());
        }
    }

    private void pedirNome(long uid) {
        final EditText input = new EditText(this);
        input.setHint("Ex.: Aniversário do Zé");
        input.setText("Churrasco de " + params.adultos + " adultos");
        input.setSelectAllOnFocus(true);
        int pad = dp(20);
        new AlertDialog.Builder(this)
                .setTitle("Nome do churrasco")
                .setView(input, pad, dp(8), pad, 0)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Salvar", (d, w) -> {
                    String n = input.getText().toString().trim();
                    persistir(uid, n.isEmpty() ? "Churrasco" : n);
                })
                .show();
    }

    private void persistir(long uid, String nomeFinal) {
        Churrasco ch = new Churrasco();
        ch.id = editId;
        ch.usuarioId = uid;
        ch.nome = nomeFinal;
        ch.params.adultos = params.adultos;
        ch.params.criancas = params.criancas;
        ch.params.duracaoHoras = params.duracaoHoras;
        ch.params.tipo = params.tipo;
        ch.params.carneComOsso = params.carneComOsso;
        ch.params.percentualAlcool = params.percentualAlcool;
        ch.params.incluirCerveja = params.incluirCerveja;
        ch.params.incluirRefriAgua = params.incluirRefriAgua;
        ch.params.incluirSuco = params.incluirSuco;
        ch.params.incluirVinho = params.incluirVinho;
        ch.params.incluirAcompanhamentos = params.incluirAcompanhamentos;
        ch.params.cortesPreferidos = new HashSet<>(params.cortesPreferidos);
        ch.params.cortesManuais = params.cortesManuais;

        repo.salvar(ch);
        Toast.makeText(this, editId > 0 ? "Churrasco atualizado" : "Churrasco salvo",
                Toast.LENGTH_SHORT).show();

        Intent home = new Intent(this, HomeActivity.class);
        home.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(home);
        finish();
    }
}
