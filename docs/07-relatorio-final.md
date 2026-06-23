# 7. Relatório final — decisões técnicas e limitações

## 7.1 Resumo do que foi entregue

Um MVP funcional Android do **Churrascômetro**, cobrindo:

- Cadastro/login de usuário e sessão persistente.
- Formulário do churrasco e geração de estimativa realista.
- Lista de compras editável (curadoria de cortes) com recálculo ao vivo.
- Comparação de 3 mercados por custo-benefício (preço + distância).
- CRUD dos churrascos por usuário (criar, listar, editar, excluir).
- Testes de unidade da lógica de cálculo.
- Documentação completa (esta pasta `docs/`).

## 7.2 Decisões técnicas

| Decisão | Alternativas | Por que essa |
|---------|--------------|--------------|
| **Java + Activities/XML** | Kotlin, Jetpack Compose | O projeto já nasceu em Java; Activities/XML têm menor curva e custo, suficientes para o escopo. |
| **SQLite via `SQLiteOpenHelper`** | Room, arquivos JSON, SharedPreferences | CRUD relacional sem adicionar dependências/anotações; Room exigiria processador de anotações. |
| **`SharedPreferences` para sessão** | Token, DataStore | Guardar só o `id` do usuário logado é simples e suficiente. |
| **Domínio puro (`Calculadora`, `Catalogo`)** | Lógica dentro das Activities | Permite **testes na JVM** sem emulador e mantém a regra de negócio isolada da UI. |
| **Dados de mercado fixos no código** | API de preços/geolocalização | Escopo de teste; remove dependência de rede/credenciais e torna a demo determinística. |
| **Carne em passos de 0,5 kg + maior resto** | Arredondar a 0,1 kg | Reflete como se compra carne e evita "porções fantasma"; soma fecha com o total. |
| **Variedade limitada pela quantidade** | Sempre todos os cortes | Evita sugerir 6 cortes para 2 pessoas (desperdício e irrealismo). |
| **Curadoria na própria lista (⊖ / chips ➕)** | Tela separada de seleção | Menos telas, edição no contexto, recálculo imediato. |
| **Custo efetivo = produtos + deslocamento** | Só menor preço | Captura o trade-off real preço × distância, que é o diferencial do produto. |

## 7.3 Métricas do projeto

- Telas: 4 (Login, Home, Formulário, Resultado).
- Tabelas: 2 (`usuarios`, `churrascos`).
- Catálogo: 8 cortes, 5 bebidas, 4 acompanhamentos, 3 suprimentos × 3 mercados.
- Testes de unidade: 11 (lógica de cálculo).
- Dependências de runtime: AndroidX AppCompat, Material, Activity, ConstraintLayout.

## 7.4 Limitações conhecidas

1. **Preços e distâncias são fixos** — não há integração com API real nem
   geolocalização; servem para demonstrar o modelo de decisão.
2. **Senha em texto puro** no SQLite — aceitável para protótipo local, inadequado
   para produção (falta hash + salt, ex.: BCrypt).
3. **Sem recuperação de senha / validação de e-mail.**
4. **Distância fixa por mercado** (não calcula a partir do endereço real do usuário).
5. **Sem sincronização entre dispositivos** — dados vivem só no aparelho.
6. **Testes de UI** não automatizados (apenas a lógica tem testes); a navegação é
   validada manualmente (ver [demonstração](06-demonstracao-funcional.md)).
7. **Heurísticas de consumo** são estimativas de planejamento, não medições —
   calibráveis conforme feedback de uso.

## 7.5 Trabalhos futuros

- Hash de senha e fluxo de recuperação.
- API de preços e cálculo de distância por geolocalização/CEP do usuário.
- Exportar/compartilhar a lista (texto, PDF) e marcar itens como comprados.
- Migrar persistência para Room e/ou sincronização em nuvem.
- Testes instrumentados (Espresso) para a navegação e o CRUD.
- Histórico de preços e sugestão de melhor dia/loja.

## 7.6 Conclusão

O MVP cumpre o objetivo central: transformar poucas informações em uma **lista de
compras realista** e em uma **recomendação de onde comprar** que considera o custo
total — não apenas o preço de prateleira. A arquitetura em camadas com domínio
testável dá base para evoluir os pontos listados sem reescrever o núcleo.
