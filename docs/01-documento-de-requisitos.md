# 1. Documento de requisitos

## 1.1 Visão geral

O **Churrascômetro** é um aplicativo Android que ajuda o usuário a planejar um
churrasco: a partir de poucas informações (convidados, duração, tipo e o que
incluir), o app calcula **quantidades realistas** de carnes, bebidas,
acompanhamentos e suprimentos, monta a lista de compras e indica **em qual dos 3
mercados** comprar, considerando preço dos produtos **e** o custo de deslocamento
até a loja.

A comparação de preços é uma parceria fictícia com a **ListaSmart** (compras
inteligentes), usada como contexto visual do produto.

## 1.2 Objetivos

- Eliminar o desperdício e o "chute" na hora de comprar carne/bebida.
- Mostrar, de forma clara, **qual mercado dá o melhor custo-benefício real**
  (não apenas o menor preço de prateleira).
- Permitir que o usuário salve, edite e exclua seus churrascos.

## 1.3 Escopo do MVP

Incluso:
- Cadastro/login de usuário (simulado, local).
- Formulário do churrasco e geração da estimativa.
- Lista de compras editável (curadoria de cortes).
- Comparação entre 3 mercados fixos (preço + distância).
- Persistência local (CRUD dos churrascos por usuário).

Fora do escopo (limitações assumidas):
- Integração com API real de preços/geolocalização.
- Pagamento, pedido online ou múltiplos dispositivos sincronizados.
- Recuperação de senha / verificação de e-mail.

## 1.4 Atores

| Ator | Descrição |
|------|-----------|
| Usuário | Pessoa que planeja o churrasco; cadastra-se, cria e gerencia churrascos. |
| Sistema (Churrascômetro) | Calcula quantidades e compara mercados. |
| ListaSmart (simulado) | Fonte fixa de preços e distâncias dos mercados. |

## 1.5 Requisitos funcionais

| ID | Requisito | Prioridade |
|----|-----------|------------|
| RF01 | Permitir cadastro de usuário (nome, e-mail, senha) | Alta |
| RF02 | Permitir login e manter a sessão entre execuções | Alta |
| RF03 | Permitir logout | Média |
| RF04 | Coletar dados do churrasco: adultos, crianças, duração, tipo | Alta |
| RF05 | Permitir escolher o que incluir: cerveja, refri/água, suco, vinho, acompanhamentos | Alta |
| RF06 | Permitir ajustar o % de adultos que bebem álcool e a opção "carne com osso" | Média |
| RF07 | Calcular as quantidades recomendadas por categoria | Alta |
| RF08 | Limitar a variedade de cortes conforme a quantidade total de carne | Alta |
| RF09 | Gerar lista de compras agrupada por categoria, com preços | Alta |
| RF10 | Permitir editar a lista: remover e adicionar cortes, recalculando na hora | Alta |
| RF11 | Comparar o custo em 3 mercados, somando o deslocamento (ida/volta) | Alta |
| RF12 | Indicar o melhor custo-benefício, o mais barato e o mais próximo | Alta |
| RF13 | Salvar um churrasco vinculado ao usuário logado | Alta |
| RF14 | Listar os churrascos salvos do usuário | Alta |
| RF15 | Editar um churrasco salvo | Alta |
| RF16 | Excluir um churrasco salvo (com confirmação) | Alta |

## 1.6 Requisitos não funcionais

| ID | Requisito |
|----|-----------|
| RNF01 | Funcionar offline (sem dependência de rede). |
| RNF02 | Tempo de resposta do cálculo imperceptível (< 100 ms). |
| RNF03 | Persistência local confiável (SQLite). |
| RNF04 | Interface em português, padrão Material 3, acessível em telas pequenas. |
| RNF05 | `minSdk 24` (Android 7.0) ou superior. |
| RNF06 | Lógica de cálculo coberta por testes automatizados. |

## 1.7 Histórias de usuário

- **US01** — "Como anfitrião, quero informar quantas pessoas vêm para receber a
  quantidade certa de carne, sem sobrar nem faltar."
- **US02** — "Como usuário, quero remover um corte que não gosto e ver o preço
  recalcular na hora."
- **US03** — "Como comprador, quero saber se vale a pena ir ao mercado mais
  barato mesmo ele sendo mais longe."
- **US04** — "Como usuário, quero salvar meus churrascos para reaproveitar e
  editar depois."

## 1.8 Regras de negócio (resumo)

- **RN01** — Consumo base: 400 g de carne por adulto e 200 g por criança
  (referência: 4 h, churrasco tradicional).
- **RN02** — "Carne com osso" aumenta o peso total em 25%.
- **RN03** — Com acompanhamentos, reduz-se a carne pura em ~12%.
- **RN04** — A carne é comprada em frações de **0,5 kg**, com mínimo de 0,5 kg
  por corte.
- **RN05** — A variedade de cortes é limitada pela quantidade total de carne
  (ver [modelagem](04-fluxogramas-e-diagramas.md)).
- **RN06** — Custo de deslocamento = distância × 2 (ida/volta) × R$ 1,20/km.
- **RN07** — Melhor custo-benefício = menor (produtos + deslocamento).
