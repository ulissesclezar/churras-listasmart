package com.example.churrascometro.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;

import com.example.churrascometro.model.Churrasco;
import com.example.churrascometro.model.Usuario;

import java.util.ArrayList;
import java.util.List;

/** Acesso a dados: CRUD de usuários e churrascos sobre o {@link DbHelper}. */
public class Repositorio {

    private final DbHelper helper;

    public Repositorio(Context context) {
        this.helper = new DbHelper(context);
    }

    // ===================== Usuários =====================

    /** Cadastra um usuário. Retorna o id, ou -1 se o e-mail já existe. */
    public long registrar(String nome, String email, String senha) {
        ContentValues v = new ContentValues();
        v.put("nome", nome);
        v.put("email", email.trim().toLowerCase());
        v.put("senha", senha);
        try {
            return helper.getWritableDatabase().insertOrThrow(DbHelper.T_USUARIOS, null, v);
        } catch (SQLiteConstraintException e) {
            return -1; // e-mail duplicado
        }
    }

    /** Valida login. Retorna o usuário ou null se as credenciais não batem. */
    public Usuario autenticar(String email, String senha) {
        Cursor c = helper.getReadableDatabase().query(DbHelper.T_USUARIOS,
                new String[]{"id", "nome", "email"},
                "email = ? AND senha = ?",
                new String[]{email.trim().toLowerCase(), senha},
                null, null, null);
        try {
            if (c.moveToFirst()) {
                return new Usuario(c.getLong(0), c.getString(1), c.getString(2));
            }
            return null;
        } finally {
            c.close();
        }
    }

    public Usuario usuario(long id) {
        Cursor c = helper.getReadableDatabase().query(DbHelper.T_USUARIOS,
                new String[]{"id", "nome", "email"}, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (c.moveToFirst()) {
                return new Usuario(c.getLong(0), c.getString(1), c.getString(2));
            }
            return null;
        } finally {
            c.close();
        }
    }

    // ===================== Churrascos =====================

    /** Insere (id <= 0) ou atualiza um churrasco. Retorna o id final. */
    public long salvar(Churrasco ch) {
        ContentValues v = new ContentValues();
        v.put("usuario_id", ch.usuarioId);
        v.put("nome", ch.nome);
        v.put("adultos", ch.params.adultos);
        v.put("criancas", ch.params.criancas);
        v.put("duracao", ch.params.duracaoHoras);
        v.put("tipo", ch.params.tipo);
        v.put("osso", ch.params.carneComOsso ? 1 : 0);
        v.put("alcool", ch.params.percentualAlcool);
        v.put("cerveja", ch.params.incluirCerveja ? 1 : 0);
        v.put("refri", ch.params.incluirRefriAgua ? 1 : 0);
        v.put("suco", ch.params.incluirSuco ? 1 : 0);
        v.put("vinho", ch.params.incluirVinho ? 1 : 0);
        v.put("acomp", ch.params.incluirAcompanhamentos ? 1 : 0);
        v.put("cortes", Churrasco.cortesParaCsv(ch.params.cortesPreferidos));
        v.put("cortes_manuais", ch.params.cortesManuais ? 1 : 0);

        SQLiteDatabase db = helper.getWritableDatabase();
        if (ch.id <= 0) {
            v.put("criado_em", System.currentTimeMillis());
            return db.insert(DbHelper.T_CHURRASCOS, null, v);
        } else {
            db.update(DbHelper.T_CHURRASCOS, v, "id = ?", new String[]{String.valueOf(ch.id)});
            return ch.id;
        }
    }

    public List<Churrasco> listar(long usuarioId) {
        List<Churrasco> out = new ArrayList<>();
        Cursor c = helper.getReadableDatabase().query(DbHelper.T_CHURRASCOS, null,
                "usuario_id = ?", new String[]{String.valueOf(usuarioId)},
                null, null, "criado_em DESC");
        try {
            while (c.moveToNext()) out.add(ler(c));
        } finally {
            c.close();
        }
        return out;
    }

    public Churrasco buscar(long id) {
        Cursor c = helper.getReadableDatabase().query(DbHelper.T_CHURRASCOS, null,
                "id = ?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            return c.moveToFirst() ? ler(c) : null;
        } finally {
            c.close();
        }
    }

    public void excluir(long id) {
        helper.getWritableDatabase().delete(DbHelper.T_CHURRASCOS,
                "id = ?", new String[]{String.valueOf(id)});
    }

    private Churrasco ler(Cursor c) {
        Churrasco ch = new Churrasco();
        ch.id = c.getLong(c.getColumnIndexOrThrow("id"));
        ch.usuarioId = c.getLong(c.getColumnIndexOrThrow("usuario_id"));
        ch.nome = c.getString(c.getColumnIndexOrThrow("nome"));
        ch.criadoEm = c.getLong(c.getColumnIndexOrThrow("criado_em"));
        ch.params.adultos = c.getInt(c.getColumnIndexOrThrow("adultos"));
        ch.params.criancas = c.getInt(c.getColumnIndexOrThrow("criancas"));
        ch.params.duracaoHoras = c.getInt(c.getColumnIndexOrThrow("duracao"));
        ch.params.tipo = c.getString(c.getColumnIndexOrThrow("tipo"));
        ch.params.carneComOsso = c.getInt(c.getColumnIndexOrThrow("osso")) == 1;
        ch.params.percentualAlcool = c.getInt(c.getColumnIndexOrThrow("alcool"));
        ch.params.incluirCerveja = c.getInt(c.getColumnIndexOrThrow("cerveja")) == 1;
        ch.params.incluirRefriAgua = c.getInt(c.getColumnIndexOrThrow("refri")) == 1;
        ch.params.incluirSuco = c.getInt(c.getColumnIndexOrThrow("suco")) == 1;
        ch.params.incluirVinho = c.getInt(c.getColumnIndexOrThrow("vinho")) == 1;
        ch.params.incluirAcompanhamentos = c.getInt(c.getColumnIndexOrThrow("acomp")) == 1;
        ch.params.cortesPreferidos = Churrasco.cortesDeCsv(c.getString(c.getColumnIndexOrThrow("cortes")));
        ch.params.cortesManuais = c.getInt(c.getColumnIndexOrThrow("cortes_manuais")) == 1;
        return ch;
    }
}
