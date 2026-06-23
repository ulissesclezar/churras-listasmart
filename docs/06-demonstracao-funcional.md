# 6. Demonstração funcional

Roteiro para validar o MVP de ponta a ponta. Anexe as capturas de tela onde
indicado (`![...](img/...)`).

## 6.1 Preparação

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Ou abra o projeto no Android Studio e use **Run** em um emulador/aparelho.

## 6.2 Roteiro (caminho feliz)

| # | Ação | Resultado esperado |
|---|------|--------------------|
| 1 | Abrir o app | Tela de **Login**. |
| 2 | Tocar "Não tem conta? Cadastre-se", preencher nome/e-mail/senha, "Cadastrar" | Entra logado, vai para **Meus churrascos** (lista vazia). |
| 3 | Tocar **+ Novo churrasco** | Abre o **Formulário**. |
| 4 | Definir 8 adultos, 2 crianças, tipo Tradicional, 4 h; marcar Cerveja e Refri/Água | Campos atualizados. |
| 5 | Tocar **Gerar lista de compras** | Abre o **Resultado** com lista, total e comparação dos 3 mercados. |
| 6 | Na lista, tocar **⊖** em "Linguiça" | Item sai; total e mercados **recalculam** na hora. |
| 7 | Tocar um chip **➕** (ex.: Costela) | Corte entra na lista; valores recalculam. |
| 8 | Conferir o banner verde | Mostra o mercado de **melhor custo-benefício** e o total. |
| 9 | Tocar **Salvar churrasco**, dar um nome | Toast "Churrasco salvo"; volta para a lista com o item. |
| 10 | Tocar no card salvo (ou ✎) | Reabre o **Formulário pré-preenchido**. |
| 11 | Alterar adultos para 20, gerar e **Salvar** | Item **atualizado** na lista (custo maior). |
| 12 | Tocar **🗑** e confirmar | Item removido da lista. |
| 13 | Tocar **Sair** e reabrir o app | Volta para **Login** (sessão encerrada). |

## 6.3 Cenários de validação da lógica

| Cenário | Entrada | Esperado |
|---------|---------|----------|
| Pouca gente | 2 adultos | 1 único corte, ≥ 0,5 kg |
| Muita gente | 30 adultos | 5–6 cortes diferentes |
| Mais perto ≠ mais barato | padrão | Líder é "mais barato" mas Assaí vence no efetivo |
| Sem bebidas | desmarcar tudo | Lista sem cerveja/refrigerante |
| Acompanhamentos | marcar chip | Aparecem pão de alho, queijo, farofa, vinagrete |

Esses cenários estão automatizados em
[CalculadoraTest.java](../app/src/test/java/com/example/churrascometro/CalculadoraTest.java):

```bash
./gradlew :app:testDebugUnitTest
```

## 6.4 Capturas de tela

> Substitua pelos prints reais ao rodar no aparelho/emulador.

- `img/01-login.png` — login/cadastro
- `img/02-home.png` — meus churrascos
- `img/03-form.png` — formulário
- `img/04-resultado.png` — lista + comparação
