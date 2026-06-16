package com.example.churrascometro.model;

import java.util.HashSet;
import java.util.Set;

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
    public boolean incluirAcompanhamentos = false;

    /**
     * Cortes de carne escolhidos (ids do {@link Catalogo}).
     * No modo automático, é ignorado e o sistema escolhe pela quantidade.
     */
    public Set<String> cortesPreferidos = new HashSet<>();

    /**
     * Quando true, a lista de cortes é CURADA pelo usuário: usa exatamente
     * {@link #cortesPreferidos} (mesmo vazio), sem o limite automático de variedade.
     * Quando false, o sistema sugere os cortes conforme a quantidade.
     */
    public boolean cortesManuais = false;

    public boolean tipoCompleto() {
        return tipo != null && tipo.startsWith("Completo");
    }
}
