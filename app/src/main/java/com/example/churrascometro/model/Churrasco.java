package com.example.churrascometro.model;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Um churrasco salvo por um usuário: nome + os parâmetros que geram a lista.
 * É o "dado principal" do CRUD (criar, listar, editar, excluir).
 */
public class Churrasco {

    public long id = -1;            // -1 = ainda não salvo
    public long usuarioId;
    public String nome;
    public long criadoEm;
    public final ParametrosChurrasco params = new ParametrosChurrasco();

    /** Serializa os cortes preferidos como CSV (para guardar no banco). */
    public static String cortesParaCsv(Set<String> cortes) {
        if (cortes == null || cortes.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (String c : cortes) {
            if (sb.length() > 0) sb.append(',');
            sb.append(c);
        }
        return sb.toString();
    }

    /** Lê um CSV de cortes de volta para um conjunto. */
    public static Set<String> cortesDeCsv(String csv) {
        Set<String> out = new LinkedHashSet<>();
        if (csv == null) return out;
        for (String parte : csv.split(",")) {
            String t = parte.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }
}
