package com.example.churrascometro;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.churrascometro.data.Repositorio;
import com.example.churrascometro.data.Sessao;
import com.example.churrascometro.model.Calculadora;
import com.example.churrascometro.model.Churrasco;
import com.example.churrascometro.model.Usuario;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Lista os churrascos salvos do usuário logado (listar, editar, excluir). */
public class HomeActivity extends AppCompatActivity {

    private static final Locale BR = new Locale("pt", "BR");
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(BR);

    private Repositorio repo;
    private long usuarioId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repo = new Repositorio(this);
        usuarioId = Sessao.usuarioLogado(this);

        if (usuarioId == -1) {
            irParaLogin();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        Usuario u = repo.usuario(usuarioId);
        if (u != null) {
            ((TextView) findViewById(R.id.saudacao)).setText("Olá, " + u.nome.split(" ")[0]);
        }

        findViewById(R.id.btnNovo).setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity.class)));

        ((MaterialButton) findViewById(R.id.btnSair)).setOnClickListener(v -> {
            Sessao.sair(this);
            irParaLogin();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (usuarioId != -1) carregarLista();
    }

    private void carregarLista() {
        LinearLayout container = findViewById(R.id.listaContainer);
        container.removeAllViews();

        List<Churrasco> churrascos = repo.listar(usuarioId);
        findViewById(R.id.vazio).setVisibility(churrascos.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Churrasco ch : churrascos) {
            View row = inflater.inflate(R.layout.row_churrasco, container, false);

            ((TextView) row.findViewById(R.id.chNome)).setText(ch.nome);
            ((TextView) row.findViewById(R.id.chResumo)).setText(resumo(ch));

            double custo = Calculadora.calcular(ch.params).melhor().custoEfetivo;
            ((TextView) row.findViewById(R.id.chCusto))
                    .setText(moeda.format(custo) + " (melhor opção)");

            row.setOnClickListener(v -> abrirEdicao(ch.id));
            ((ImageButton) row.findViewById(R.id.chEditar))
                    .setOnClickListener(v -> abrirEdicao(ch.id));
            ((ImageButton) row.findViewById(R.id.chExcluir))
                    .setOnClickListener(v -> confirmarExclusao(ch));

            container.addView(row);
        }
    }

    private String resumo(Churrasco ch) {
        return ch.params.adultos + " adultos · " + ch.params.criancas + " crianças · "
                + ch.params.tipo + " · " + ch.params.duracaoHoras + "h";
    }

    private void abrirEdicao(long id) {
        Intent it = new Intent(this, MainActivity.class);
        it.putExtra(MainActivity.EXTRA_CHURRASCO_ID, id);
        startActivity(it);
    }

    private void confirmarExclusao(Churrasco ch) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir churrasco")
                .setMessage("Remover \"" + ch.nome + "\"? Essa ação não pode ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> {
                    repo.excluir(ch.id);
                    carregarLista();
                })
                .show();
    }

    private void irParaLogin() {
        Intent it = new Intent(this, LoginActivity.class);
        it.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(it);
        finish();
    }
}
