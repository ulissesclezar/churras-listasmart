# 5. Apresentação técnica

> Roteiro de slides (um bloco `##` = um slide). Pode ser apresentado direto deste
> Markdown ou exportado para PPTX/PDF.

## Slide 1 — Churrascômetro × ListaSmart

Calculadora de churrasco para Android que estima quantidades e aponta o
**melhor mercado** considerando preço **e** distância.
Projeto acadêmico — MVP funcional.

## Slide 2 — O problema

- Planejar churrasco é no "chute": sobra ou falta carne/bebida.
- O mercado "mais barato" pode sair mais caro depois de rodar a cidade.
- Falta uma ferramenta que junte **quanto comprar** e **onde comprar**.

## Slide 3 — A solução

- Informe convidados, duração e o que incluir.
- O app calcula a lista realista (carne em frações de 0,5 kg).
- Compara 3 mercados pelo **custo efetivo** = produtos + deslocamento.
- O usuário salva, edita e exclui seus churrascos.

## Slide 4 — Arquitetura

- Android nativo (Java), Material 3.
- 3 camadas: UI (Activities) → Domínio (`Calculadora`, `Catalogo`) → Dados
  (`Repositorio` + SQLite + `Sessao`).
- Domínio puro (sem Android) → testável na JVM.
- Sem rede: dados de mercado fixos e pré-definidos.

## Slide 5 — A lógica de cálculo

- Base: 400 g/adulto, 200 g/criança; ajustes por duração, tipo, osso e acompanhamentos.
- **Variedade proporcional à quantidade** (pouca carne → poucos cortes).
- Distribuição realista pelo **método do maior resto** (mínimo 0,5 kg/corte).
- Bebidas, acompanhamentos e suprimentos por heurísticas (latas/hora, etc.).

## Slide 6 — Custo-benefício por distância

- `deslocamento = distância × 2 × R$ 1,20/km`.
- `custo efetivo = produtos + deslocamento`.
- Selos: **melhor** (menor custo efetivo), **mais barato**, **mais perto** —
  evidenciando o trade-off preço × distância.

## Slide 7 — Persistência e usuários

- Cadastro/login simulados, locais (SQLite).
- Sessão persistente (`SharedPreferences`).
- CRUD completo dos churrascos por usuário.

## Slide 8 — Qualidade

- 11 testes de unidade cobrindo as regras de cálculo (variedade, mínimo por
  corte, preferências, acompanhamentos, comparação de mercados).
- Build reprodutível via Gradle.

## Slide 9 — Demonstração

Ver [06-demonstracao-funcional.md](06-demonstracao-funcional.md): cadastro →
novo churrasco → ajuste da lista → comparação → salvar → editar → excluir.

## Slide 10 — Limitações e próximos passos

- Preços/distâncias fixos (sem API real).
- Senha em texto puro (trocar por hash).
- Evoluções: API de preços/geolocalização, hash de senha, exportar/compartilhar
  lista, testes de UI instrumentados.

## Slide 11 — Obrigado

Repositório, documentação em `docs/` e APK de demonstração disponíveis.
