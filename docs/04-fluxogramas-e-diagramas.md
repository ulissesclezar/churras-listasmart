# 4. Fluxogramas e diagramas

## 4.1 Arquitetura (camadas)

```mermaid
flowchart TB
    subgraph UI["Camada de UI (Activities + XML)"]
        L[LoginActivity]
        H[HomeActivity]
        M[MainActivity]
        R[ResultActivity]
    end
    subgraph DOM["Domínio (model)"]
        C[Calculadora]
        CAT[Catalogo<br/>dados fixos]
        P[ParametrosChurrasco]
    end
    subgraph DATA["Dados (data)"]
        REP[Repositorio]
        DB[(SQLite<br/>DbHelper)]
        S[Sessao<br/>SharedPreferences]
    end

    L --> REP
    L --> S
    H --> REP
    H --> C
    M --> REP
    R --> C
    R --> REP
    R --> S
    C --> CAT
    C --> P
    REP --> DB
```

A UI não fala direto com o banco: passa pelo `Repositorio`. A `Calculadora` é
pura (sem Android), por isso é testável na JVM.

## 4.2 Fluxo do usuário (navegação + decisões)

```mermaid
flowchart TD
    A([Abrir app]) --> B{Sessão ativa?}
    B -- não --> C[Login/Cadastro]
    C --> D{Credenciais ok?}
    D -- não --> C
    D -- sim --> E[Meus churrascos]
    B -- sim --> E
    E --> F{Ação}
    F -- Novo --> G[Formulário vazio]
    F -- Editar --> H[Formulário preenchido]
    F -- Excluir --> I[Confirma e remove] --> E
    G --> J[Resultado]
    H --> J
    J --> K{Ajustar lista?}
    K -- sim --> J
    K -- salvar --> L[Grava no SQLite] --> E
```

## 4.3 Algoritmo de cálculo (núcleo)

```mermaid
flowchart TD
    A[Parâmetros] --> B[Carne total g = 400·adultos + 200·crianças]
    B --> C[× fatorDuração × fatorTipo × fatorOsso × fatorAcomp]
    C --> D{Cortes manuais?}
    D -- sim --> E[Usa exatamente os cortes escolhidos]
    D -- não --> F[Limita variedade pela quantidade<br/>tabela 4.4]
    E --> G[Reparte peso em passos de 0,5 kg<br/>método do maior resto, mín. 0,5 kg]
    F --> G
    G --> H[Calcula bebidas, acompanhamentos e suprimentos]
    H --> I[Monta lista de itens]
    I --> J[Para cada mercado: Σ itens + deslocamento]
    J --> K[Elege melhor custo-benefício / mais barato / mais perto]
```

Implementação: [Calculadora.java](../app/src/main/java/com/example/churrascometro/model/Calculadora.java).

## 4.4 Regra de variedade de cortes

| Carne total | Nº máximo de cortes |
|-------------|---------------------|
| < 1,5 kg | 1 |
| 1,5 – 3 kg | 2 |
| 3 – 5 kg | 3 |
| 5 – 8 kg | 4 |
| 8 – 12 kg | 5 |
| > 12 kg | 6 |

No modo automático, os cortes entram por ordem de **prioridade**; o peso é
distribuído proporcionalmente ao **share** de cada corte.

## 4.5 Sequência — salvar um churrasco

```mermaid
sequenceDiagram
    actor U as Usuário
    participant R as ResultActivity
    participant S as Sessao
    participant Rep as Repositorio
    participant DB as SQLite

    U->>R: toca "Salvar churrasco"
    R->>S: usuarioLogado()
    S-->>R: id do usuário
    R->>U: pede nome (se for novo)
    U-->>R: confirma nome
    R->>Rep: salvar(Churrasco)
    Rep->>DB: insert/update
    DB-->>Rep: id
    Rep-->>R: ok
    R->>U: volta para "Meus churrascos" (lista atualizada)
```
