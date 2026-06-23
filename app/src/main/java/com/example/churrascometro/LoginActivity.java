package com.example.churrascometro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.churrascometro.data.Repositorio;
import com.example.churrascometro.data.Sessao;
import com.example.churrascometro.model.Usuario;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

/** Login e cadastro (simulados, com dados locais). */
public class LoginActivity extends AppCompatActivity {

    private Repositorio repo;
    private boolean modoCadastro = false;

    private TextView tituloForm;
    private TextInputLayout campoNome;
    private EditText inputNome, inputEmail, inputSenha;
    private MaterialButton btnPrimario, btnAlternar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repo = new Repositorio(this);

        // Já logado? vai direto para a lista.
        if (Sessao.logado(this)) {
            irParaHome();
            return;
        }

        setContentView(R.layout.activity_login);

        tituloForm = findViewById(R.id.tituloForm);
        campoNome = findViewById(R.id.campoNome);
        inputNome = findViewById(R.id.inputNome);
        inputEmail = findViewById(R.id.inputEmail);
        inputSenha = findViewById(R.id.inputSenha);
        btnPrimario = findViewById(R.id.btnPrimario);
        btnAlternar = findViewById(R.id.btnAlternar);

        btnPrimario.setOnClickListener(v -> enviar());
        btnAlternar.setOnClickListener(v -> alternarModo());
    }

    private void alternarModo() {
        modoCadastro = !modoCadastro;
        campoNome.setVisibility(modoCadastro ? View.VISIBLE : View.GONE);
        tituloForm.setText(modoCadastro ? "Criar conta" : "Entrar");
        btnPrimario.setText(modoCadastro ? "Cadastrar" : "Entrar");
        btnAlternar.setText(modoCadastro
                ? "Já tem conta? Entrar"
                : "Não tem conta? Cadastre-se");
    }

    private void enviar() {
        String email = texto(inputEmail);
        String senha = texto(inputSenha);

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(senha)) {
            Toast.makeText(this, "Preencha e-mail e senha", Toast.LENGTH_SHORT).show();
            return;
        }

        if (modoCadastro) {
            String nome = texto(inputNome);
            if (TextUtils.isEmpty(nome)) {
                Toast.makeText(this, "Informe seu nome", Toast.LENGTH_SHORT).show();
                return;
            }
            long id = repo.registrar(nome, email, senha);
            if (id == -1) {
                Toast.makeText(this, "Este e-mail já está cadastrado", Toast.LENGTH_LONG).show();
                return;
            }
            Sessao.entrar(this, id);
            irParaHome();
        } else {
            Usuario u = repo.autenticar(email, senha);
            if (u == null) {
                Toast.makeText(this, "E-mail ou senha incorretos", Toast.LENGTH_LONG).show();
                return;
            }
            Sessao.entrar(this, u.id);
            irParaHome();
        }
    }

    private void irParaHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }

    private String texto(EditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }
}
