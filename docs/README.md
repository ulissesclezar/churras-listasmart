# Churrascômetro × ListaSmart — Documentação do projeto

Calculadora de churrasco para Android que estima as quantidades certas de carne,
bebidas, acompanhamentos e suprimentos a partir do perfil da festa e compara o
**custo-benefício** de 3 mercados, considerando preço **e** distância.

## Índice das entregas

| # | Entrega | Documento |
|---|---------|-----------|
| 1 | Documento de requisitos | [01-documento-de-requisitos.md](01-documento-de-requisitos.md) |
| 2 | Protótipo das telas | [02-prototipo-das-telas.md](02-prototipo-das-telas.md) |
| 3 | Modelagem de dados | [03-modelagem-de-dados.md](03-modelagem-de-dados.md) |
| 4 | Fluxogramas e diagramas | [04-fluxogramas-e-diagramas.md](04-fluxogramas-e-diagramas.md) |
| 5 | Código-fonte do MVP | `app/` (este repositório) |
| 6 | Apresentação técnica | [05-apresentacao-tecnica.md](05-apresentacao-tecnica.md) |
| 7 | Demonstração funcional | [06-demonstracao-funcional.md](06-demonstracao-funcional.md) |
| 8 | Relatório final | [07-relatorio-final.md](07-relatorio-final.md) |

## Resumo técnico

- **Plataforma:** Android nativo (Java), `minSdk 24`, `targetSdk 36`.
- **UI:** Material 3 (Material Components), layouts em XML.
- **Persistência:** SQLite local (`SQLiteOpenHelper`) + `SharedPreferences` (sessão).
- **Sem dependências externas de rede** — mercados, preços e distâncias são fixos/pré-definidos.
- **Testes:** JUnit (lógica de cálculo), executados na JVM.

## Como compilar e rodar

```bash
./gradlew :app:assembleDebug        # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest    # roda os testes de unidade
```

Instalar em um aparelho conectado:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
