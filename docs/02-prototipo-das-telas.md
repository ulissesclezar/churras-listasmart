# 2. Protótipo das telas

O app tem 4 telas. Abaixo, o wireframe de cada uma e o mapa de navegação.
A identidade visual usa a paleta: brasa `#EA4B41` (ações), navy `#1C2536`
(cabeçalhos), verde ListaSmart `#15A37F` (destaques) sobre fundo creme `#FBF6EF`.

## 2.1 Mapa de navegação

```mermaid
flowchart LR
    L[Login / Cadastro] --> H[Meus churrascos]
    H -->|+ Novo| F[Formulário]
    H -->|Editar| F
    H -->|Excluir| H
    F -->|Gerar lista| R[Resultado]
    R -->|Salvar| H
    H -->|Sair| L
```

## 2.2 Tela 1 — Login / Cadastro

```
┌─────────────────────────────┐
│        🔥 Churrascômetro      │
│  Planeje, compare, economize │
│ ┌─────────────────────────┐ │
│ │ Entrar                  │ │
│ │ [ Nome ]  (só cadastro) │ │
│ │ [ E-mail ]              │ │
│ │ [ Senha ]            👁  │ │
│ │ [    Entrar    ] (brasa)│ │
│ │  Não tem conta? Cadastre│ │
│ └─────────────────────────┘ │
└─────────────────────────────┘
```
Alterna entre "Entrar" e "Criar conta" no mesmo formulário.

## 2.3 Tela 2 — Meus churrascos (lista / CRUD)

```
┌─────────────────────────────┐
│ Olá, Ulisses          Sair  │
│ Seus churrascos salvos      │
├─────────────────────────────┤
│ [   + Novo churrasco   ]    │
│ ┌─────────────────────────┐ │
│ │ Aniversário do Zé   ✎ 🗑│ │
│ │ 8 adultos · 2 crianças  │ │
│ │ R$ 295 (melhor opção)   │ │
│ └─────────────────────────┘ │
│ ┌─────────────────────────┐ │
│ │ Confra do trampo    ✎ 🗑│ │
│ │ ...                     │ │
│ └─────────────────────────┘ │
└─────────────────────────────┘
```
Toque no card (ou ✎) edita; 🗑 exclui (com confirmação). Estado vazio com dica.

## 2.4 Tela 3 — Formulário ("montar o churrasco")

```
┌─────────────────────────────┐
│ 🔥 Churrascômetro            │
│ 👥 Convidados                │
│   [Adultos: 8] [Crianças: 2] │
│ 🍖 O churrasco               │
│   Tipo:  [ Tradicional  ▾ ]  │
│   Duração: 4 h  ────●──────  │
│   Carne com osso        (⌧)  │
│ 🥤 O que incluir             │
│   (Cerveja)(Refri e água)    │
│   (Suco)(Vinho)(Acompanh.)   │
│   Álcool: 80%  ───────●───   │
│ [   Gerar lista de compras ] │
└─────────────────────────────┘
```
Chips = seleção rápida do que incluir. Em modo edição, vem pré-preenchido.

## 2.5 Tela 4 — Resultado (lista editável + comparação)

```
┌─────────────────────────────┐
│ Sua lista de compras        │
│ 8 adultos·2 crianças·3,0 kg │
│ ┌── 🏆 Melhor custo-benef. ─┐│
│ │ Assaí Atacadista          ││
│ │ R$ 295 no total           ││
│ └───────────────────────────┘│
│ 🛒 Lista de compras          │
│ ┌── Açougue ───────────────┐ │
│ │ Picanha    1,5 kg  R$95 ⊖│ │
│ │ Linguiça   1,0 kg  R$25 ⊖│ │
│ │ ➕ Adicionar: (Costela)…  │ │
│ ├── Bebidas ───────────────┤ │
│ │ Cerveja    39 latas R$188│ │
│ ├──────────────────────────┤ │
│ │ Total dos produtos  R$287│ │
│ └──────────────────────────┘ │
│ 📍 Comparação dos mercados   │
│  Assaí  3,5km  R$295 [melhor]│
│  Atacadão 1,2km R$298 [perto]│
│  Líder 14km  R$318 [+barato] │
│ [ Salvar churrasco ] [Voltar]│
└─────────────────────────────┘
```
"⊖" remove o corte; chips "➕" adicionam; tudo recalcula na hora. "Salvar"
persiste o churrasco (pede um nome na primeira vez).

## 2.6 Mockup visual

Um mockup de alta fidelidade das telas 3 e 4 (formulário + resultado) foi
produzido durante o desenvolvimento, refletindo cores, cards e a lista editável.
As capturas reais devem ser anexadas em [06-demonstracao-funcional.md](06-demonstracao-funcional.md).
