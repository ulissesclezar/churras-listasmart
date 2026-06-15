package com.example.churrascometro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.churrascometro.model.Calculadora;
import com.example.churrascometro.model.ItemLista;
import com.example.churrascometro.model.ParametrosChurrasco;
import com.example.churrascometro.model.ResultadoCalculo;
import com.example.churrascometro.model.ResultadoMercado;

import org.junit.Test;

/** Valida a lógica central do Churrascômetro (roda na JVM, sem dispositivo). */
public class CalculadoraTest {

    @Test
    public void cenarioPadrao_geraListaEComparacaoCoerentes() {
        ParametrosChurrasco p = new ParametrosChurrasco(); // 8 adultos, 2 crianças, 4h, 80%
        ResultadoCalculo r = Calculadora.calcular(p);

        // 1) Lista não vazia e carne calculada.
        assertFalse("lista não pode ser vazia", r.itens.isEmpty());
        assertTrue("deve haver carne", r.carneTotalKg > 0);

        // 2) Três mercados comparados.
        assertEquals(3, r.mercados.length);

        // 3) custo efetivo = produtos + deslocamento (em todos).
        for (ResultadoMercado m : r.mercados) {
            assertTrue(m.totalProdutos > 0);
            assertEquals(m.totalProdutos + m.deslocamento, m.custoEfetivo, 0.001);
        }

        // 4) O vencedor por custo-benefício é realmente o menor custo efetivo.
        ResultadoMercado melhor = r.melhor();
        for (ResultadoMercado m : r.mercados) {
            assertTrue(melhor.custoEfetivo <= m.custoEfetivo + 0.001);
        }
        assertTrue(melhor.melhorCustoBeneficio);
    }

    @Test
    public void carneComOsso_aumentaQuantidadeDeCarne() {
        ParametrosChurrasco semOsso = new ParametrosChurrasco();
        ParametrosChurrasco comOsso = new ParametrosChurrasco();
        comOsso.carneComOsso = true;

        double kgSem = Calculadora.calcular(semOsso).carneTotalKg;
        double kgCom = Calculadora.calcular(comOsso).carneTotalKg;

        assertTrue("com osso deve recomendar mais carne", kgCom > kgSem);
    }

    @Test
    public void semBebidas_naoIncluiCervejaNemRefri() {
        ParametrosChurrasco p = new ParametrosChurrasco();
        p.incluirCerveja = false;
        p.incluirRefriAgua = false;
        p.incluirSuco = false;
        p.incluirVinho = false;

        ResultadoCalculo r = Calculadora.calcular(p);
        for (ItemLista it : r.itens) {
            assertFalse("não deveria ter cerveja",
                    it.produto.nome.equals("Cerveja"));
            assertFalse("não deveria ter refrigerante",
                    it.produto.nome.equals("Refrigerante"));
        }
    }

    @Test
    public void maisConvidados_custaMais() {
        ParametrosChurrasco pequeno = new ParametrosChurrasco();
        pequeno.adultos = 4;
        ParametrosChurrasco grande = new ParametrosChurrasco();
        grande.adultos = 20;

        double menor = Calculadora.calcular(pequeno).melhor().custoEfetivo;
        double maior = Calculadora.calcular(grande).melhor().custoEfetivo;

        assertTrue("mais gente deve custar mais", maior > menor);
    }
}
