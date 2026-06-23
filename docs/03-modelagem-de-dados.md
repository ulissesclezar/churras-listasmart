# 3. Modelagem de dados

Há duas camadas de dados:

- **Persistente (SQLite)** — usuários e churrascos salvos.
- **Fixa/embutida (código)** — catálogo de produtos, preços por mercado e os 3
  estabelecimentos. Por decisão de escopo, esses dados são pré-definidos
  ([Catalogo.java](../app/src/main/java/com/example/churrascometro/model/Catalogo.java)).

## 3.1 Diagrama entidade-relacionamento (persistido)

```mermaid
erDiagram
    USUARIOS ||--o{ CHURRASCOS : "possui"

    USUARIOS {
        INTEGER id PK
        TEXT    nome
        TEXT    email "UNIQUE"
        TEXT    senha
    }
    CHURRASCOS {
        INTEGER id PK
        INTEGER usuario_id FK
        TEXT    nome
        INTEGER adultos
        INTEGER criancas
        INTEGER duracao
        TEXT    tipo
        INTEGER osso "0/1"
        INTEGER alcool "0-100"
        INTEGER cerveja "0/1"
        INTEGER refri "0/1"
        INTEGER suco "0/1"
        INTEGER vinho "0/1"
        INTEGER acomp "0/1"
        TEXT    cortes "CSV de ids"
        INTEGER cortes_manuais "0/1"
        INTEGER criado_em "epoch ms"
    }
```

## 3.2 Esquema SQL (DDL)

```sql
CREATE TABLE usuarios (
  id    INTEGER PRIMARY KEY AUTOINCREMENT,
  nome  TEXT NOT NULL,
  email TEXT NOT NULL UNIQUE,
  senha TEXT NOT NULL
);

CREATE TABLE churrascos (
  id             INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_id     INTEGER NOT NULL,
  nome           TEXT NOT NULL,
  adultos        INTEGER, criancas INTEGER, duracao INTEGER,
  tipo           TEXT, osso INTEGER, alcool INTEGER,
  cerveja        INTEGER, refri INTEGER, suco INTEGER, vinho INTEGER, acomp INTEGER,
  cortes         TEXT, cortes_manuais INTEGER,
  criado_em      INTEGER
);
```

Implementado em
[DbHelper.java](../app/src/main/java/com/example/churrascometro/data/DbHelper.java);
acesso via [Repositorio.java](../app/src/main/java/com/example/churrascometro/data/Repositorio.java).

## 3.3 Dicionário de dados — `churrascos`

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | INTEGER PK | Identificador. |
| `usuario_id` | INTEGER FK | Dono do registro (→ `usuarios.id`). |
| `nome` | TEXT | Título dado pelo usuário. |
| `adultos` / `criancas` | INTEGER | Nº de convidados. |
| `duracao` | INTEGER | Horas (1–8). |
| `tipo` | TEXT | Tradicional / Premium / Econômico / Completo. |
| `osso` | INTEGER | 1 = carne com osso. |
| `alcool` | INTEGER | % de adultos que bebem álcool (0–100). |
| `cerveja`/`refri`/`suco`/`vinho`/`acomp` | INTEGER | Flags do que incluir. |
| `cortes` | TEXT | Ids dos cortes escolhidos, separados por vírgula. |
| `cortes_manuais` | INTEGER | 1 = curadoria manual (usa exatamente `cortes`). |
| `criado_em` | INTEGER | Timestamp (ms) para ordenação. |

## 3.4 Modelo de domínio (objetos em memória)

```mermaid
classDiagram
    class Usuario { +long id; +String nome; +String email }
    class Churrasco { +long id; +long usuarioId; +String nome; +long criadoEm }
    class ParametrosChurrasco {
      +int adultos; +int criancas; +int duracaoHoras
      +String tipo; +boolean carneComOsso; +int percentualAlcool
      +boolean incluirCerveja/RefriAgua/Suco/Vinho/Acompanhamentos
      +Set~String~ cortesPreferidos; +boolean cortesManuais
    }
    class Estabelecimento { +String nome; +String endereco; +double distanciaKm }
    class Produto { +String id; +String categoria; +String unidade; +double[] preco; +int prioridade; +double share }
    class ItemLista { +Produto produto; +double quantidade; +String quantidadeLabel }
    class ResultadoCalculo { +List~ItemLista~ itens; +ResultadoMercado[] mercados; +double carneTotalKg }
    class ResultadoMercado { +Estabelecimento estabelecimento; +double totalProdutos; +double deslocamento; +double custoEfetivo }

    Churrasco *-- ParametrosChurrasco
    ResultadoCalculo *-- ItemLista
    ResultadoCalculo *-- ResultadoMercado
    ItemLista --> Produto
    ResultadoMercado --> Estabelecimento
```

## 3.5 Dados fixos (catálogo)

- **Estabelecimentos:** Atacadão (1,2 km), Assaí Atacadista (3,5 km),
  Mercado Líder (14 km) — todos em Criciúma/SC, com endereço e CEP fixos.
- **Produtos:** 8 cortes (cada um com `prioridade` e `share`), 5 bebidas,
  4 acompanhamentos, 3 suprimentos. Cada produto tem **3 preços** (um por mercado).
- **Usuário de origem das distâncias:** "Sua casa" (endereço fixo).
