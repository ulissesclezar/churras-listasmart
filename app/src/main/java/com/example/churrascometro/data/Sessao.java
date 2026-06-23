package com.example.churrascometro.data;

import android.content.Context;
import android.content.SharedPreferences;

/** Guarda quem está logado entre execuções (login persistente, simples). */
public final class Sessao {

    private static final String PREF = "sessao";
    private static final String KEY_ID = "usuario_id";

    private Sessao() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static void entrar(Context c, long usuarioId) {
        prefs(c).edit().putLong(KEY_ID, usuarioId).apply();
    }

    /** Id do usuário logado, ou -1 se ninguém. */
    public static long usuarioLogado(Context c) {
        return prefs(c).getLong(KEY_ID, -1);
    }

    public static boolean logado(Context c) {
        return usuarioLogado(c) != -1;
    }

    public static void sair(Context c) {
        prefs(c).edit().remove(KEY_ID).apply();
    }
}
