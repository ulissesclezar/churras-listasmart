package com.example.churrascometro.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Banco local SQLite com as tabelas de usuários e churrascos salvos. */
public class DbHelper extends SQLiteOpenHelper {

    public static final String DB_NOME = "churrascometro.db";
    public static final int DB_VERSAO = 1;

    public static final String T_USUARIOS = "usuarios";
    public static final String T_CHURRASCOS = "churrascos";

    public DbHelper(Context context) {
        super(context.getApplicationContext(), DB_NOME, null, DB_VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_USUARIOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "senha TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + T_CHURRASCOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "usuario_id INTEGER NOT NULL, "
                + "nome TEXT NOT NULL, "
                + "adultos INTEGER, criancas INTEGER, duracao INTEGER, "
                + "tipo TEXT, osso INTEGER, alcool INTEGER, "
                + "cerveja INTEGER, refri INTEGER, suco INTEGER, vinho INTEGER, acomp INTEGER, "
                + "cortes TEXT, cortes_manuais INTEGER, "
                + "criado_em INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_CHURRASCOS);
        db.execSQL("DROP TABLE IF EXISTS " + T_USUARIOS);
        onCreate(db);
    }
}
