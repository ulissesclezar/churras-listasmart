package com.example.churrascometro.model;

/** Entradas informadas pelo usuário no formulário. */
public class ParametrosChurrasco {

    public int adultos = 8;
    public int criancas = 2;
    public int duracaoHoras = 4;
    public String tipo = "Tradicional"; // Tradicional, Premium, Econômico, Completo
    public boolean carneComOsso = false;
    public int percentualAlcool = 80;   // % dos adultos que bebem álcool

    public boolean incluirCerveja = true;
    public boolean incluirRefriAgua = true;
    public boolean incluirSuco = false;
    public boolean incluirVinho = false;
}
