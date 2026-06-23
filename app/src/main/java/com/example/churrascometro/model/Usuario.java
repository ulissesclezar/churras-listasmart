package com.example.churrascometro.model;

/** Usuário do app (cadastro/login simulado, armazenado localmente). */
public class Usuario {

    public long id = -1;
    public String nome;
    public String email;

    public Usuario() {}

    public Usuario(long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }
}
