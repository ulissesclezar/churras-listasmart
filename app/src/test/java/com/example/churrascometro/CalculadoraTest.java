package com.example.churrascometro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.churrascometro.model.Calculadora;
import com.example.churrascometro.model.Catalogo;
import com.example.churrascometro.model.ItemLista;
import com.example.churrascometro.model.ParametrosChurrasco;
import com.example.churrascometro.model.Produto;
import com.example.churrascometro.model.ResultadoCalculo;
import com.example.churrascometro.model.ResultadoMercado;

import org.junit.Test;

/** Valida a lógica central do Churrascômetro (roda na JVM, sem dispositivo). */
public class CalculadoraTest {

    // ---------- helpers ----------
    private int cortes(ResultadoCalculo r) {
        int n = 0;
        for (ItemLista it : r.itens) if (it.produto.isCarne()) n++;
        return n;
    }

    private boolean contem(ResultadoCalculo r, String nome) {
        for (ItemLista it : r.itens) if (it.produto.nome.equals(nome)) return true;
        return false;
    }

    // ---------- comparação dos mercados ----------
    @Test
    public void cenarioPadrao_geraListaEComparacaoCoerentes() {
        ResultadoCalculo r = Calculadora.calcular(new ParametrosChurrasco());

        assertFalse(r.itens.isEmpty());
        assertTrue(r.carneTotalKg > 0);
        assertEquals(3, r.mercados.length);

        for (ResultadoMercado m : r.mercados) {
            assertTrue(m.totalProdutos > 0);
            assertEquals(m.totalProdutos + m.deslocamento, m.custoEfetivo, 0.001);
        }
        ResultadoMercado melhor = r.melhor();
        for (ResultadoMercado m : r.mercados) {
            assertTrue(melhor.custoEfetivo <= m.custoEfetivo + 0.001);
        }
        assertTrue(melhor.melhorCustoBeneficio);
    }

    // ---------- variedade proporcional à quantidade ----------
    @Test
    public void poucaCarne_geraPoucosCortes() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.adultos = 2;
        p.criancas = 0;            // ~0,8 kg de carne
        ResultadoCalculo r = Calculadora.calcular(p);
        assertEquals("2 pessoas devem render 1 corte", 1, cortes(r));
    }

    @Test
    public void muitaCarne_geraMaisVariedade() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.adultos = 30;
        p.criancas = 0;            // ~12 kg de carne
        ResultadoCalculo r = Calculadora.calcular(p);
        assertTrue("muita gente deve trazer variedade", cortes(r) >= 5);
    }

    @Test
    public void todoCorte_temPeloMenosMeioQuilo() {
        for (int adultos : new int[]{1, 2, 5, 10, 25}) {
            ParametrosChurrasco p = new ParametrosChurrasco();
            p.adultos = adultos;
            p.criancas = 0;
            ResultadoCalculo r = Calculadora.calcular(p);
            for (ItemLista it : r.itens) {
                if (it.produto.isCarne()) {
                    assertTrue("corte abaixo de 0,5 kg para " + adultos + " adultos",
                            it.quantidade >= 0.5 - 1e-9);
                }
            }
        }
    }

    // ---------- preferências do usuário ----------
    @Test
    public void cortesPreferidos_saoRespeitados() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.adultos = 20;                              // bastante carne
        p.cortesPreferidos.add(Catalogo.PICANHA);    // mas só quer picanha
        ResultadoCalculo r = Calculadora.calcular(p);

        assertEquals("só deve haver 1 corte", 1, cortes(r));
        assertTrue(contem(r, "Picanha"));
        assertFalse(contem(r, "Linguiça"));
    }

    @Test
    public void curadoriaManual_honraTodosOsCortesEscolhidos() {
        // Quando o usuário escolhe (modo manual), respeita exatamente a seleção,
        // mesmo com pouca quantidade — o limite de variedade vale só no automático.
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.adultos = 4;
        p.criancas = 0;
        p.cortesPreferidos.add(Catalogo.PICANHA);
        p.cortesPreferidos.add(Catalogo.MAMINHA);
        p.cortesPreferidos.add(Catalogo.COSTELA);
        p.cortesPreferidos.add(Catalogo.CONTRAFILE);
        ResultadoCalculo r = Calculadora.calcular(p);
        assertEquals("seleção manual deve ser honrada por completo", 4, cortes(r));
    }

    @Test
    public void curadoriaManualVazia_naoRepoeCortesAutomaticamente() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.cortesManuais = true; // usuário removeu tudo
        ResultadoCalculo r = Calculadora.calcular(p);
        assertEquals("sem cortes manuais, nenhuma carne", 0, cortes(r));
    }

    @Test
    public void cortesSugeridos_acompanhamComQuantidade() {
        ParametrosChurrasco pequeno = new ParametrosChurrasco();
        pequeno.adultos = 2;
        pequeno.criancas = 0;
        ParametrosChurrasco grande = new ParametrosChurrasco();
        grande.adultos = 30;
        grande.criancas = 0;
        assertTrue(Calculadora.cortesSugeridos(grande).size()
                > Calculadora.cortesSugeridos(pequeno).size());
    }

    // ---------- acompanhamentos ----------
    @Test
    public void acompanhamentos_entramSomenteQuandoPedidos() {
        ParametrosChurrasco sem = new ParametrosChurrasco();
        assertFalse(contem(Calculadora.calcular(sem), "Pão de Alho"));

        ParametrosChurrasco com = new ParametrosChurrasco();
        com.incluirAcompanhamentos = true;
        ResultadoCalculo r = Calculadora.calcular(com);
        assertTrue(contem(r, "Pão de Alho"));
        assertTrue(contem(r, "Farofa Pronta"));
    }

    // ---------- demais regras ----------
    @Test
    public void carneComOsso_aumentaQuantidadeDeCarne() {
        ParametrosChurrasco semOsso = new ParametrosChurrasco();
        ParametrosChurrasco comOsso = new ParametrosChurrasco();
        comOsso.carneComOsso = true;
        assertTrue(Calculadora.calcular(comOsso).carneTotalKg
                > Calculadora.calcular(semOsso).carneTotalKg);
    }

    @Test
    public void semBebidas_naoIncluiCervejaNemRefri() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.incluirCerveja = false;
        p.incluirRefriAgua = false;
        p.incluirSuco = false;
        p.incluirVinho = false;
        ResultadoCalculo r = Calculadora.calcular(p);
        assertFalse(contem(r, "Cerveja"));
        assertFalse(contem(r, "Refrigerante"));
    }

    @Test
    public void maisConvidados_custaMais() {
        ParametrosChurrasco pequeno = new ParametrosChurrasco();
        pequeno.adultos = 4;
        ParametrosChurrasco grande = new ParametrosChurrasco();
        grande.adultos = 20;
        assertTrue(Calculadora.calcular(grande).melhor().custoEfetivo
                > Calculadora.calcular(pequeno).melhor().custoEfetivo);
    }
}
