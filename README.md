# Reprodutor Interativo de Mídia / Playlist — Lista Duplamente Encadeada (Java)

Atividade 27 — Estrutura de Dados 1 (UniRV).

## Estrutura
- `src/playlist/dlist/`  → Lista Duplamente Encadeada manual (Track, Node, DoublyLinkedList)
- `src/playlist/player/` → lógica do reprodutor (faixa atual, loop, navegação)
- `src/playlist/ui/`     → interface gráfica Swing (`Gui`, `StructurePanel`) e interface CLI (`Cli`)
- `src/playlist/test/`   → testes sem dependências externas
- `src/playlist/Main.java` → ponto de entrada

## Requisitos
JDK 11 ou superior (testado com JDK 21).

## Compilar
    mkdir -p out
    javac -encoding UTF-8 -d out $(find src -name "*.java")

No Windows (PowerShell):

    mkdir out
    javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName

## Executar
Interface gráfica (Swing):

    java -cp out playlist.Main

Modo terminal (CLI):

    java -Dfile.encoding=UTF-8 -cp out playlist.Main --cli

Sem ambiente gráfico (por exemplo, via SSH), o programa abre a CLI automaticamente.

## Testar
    java -cp out playlist.test.Tests

## Uso (interface gráfica)
- **Topo:** faixa tocando agora e total de faixas.
- **Lista:** playlist em ordem; a faixa atual aparece em negrito com ▶. Duplo clique toca a faixa.
- **Estrutura:** desenho dos nós encadeados nos dois sentidos (início → fim e fim → início),
  com setas next (→) e prev (←), `nil` nas pontas, rótulos head/tail e o nó atual em destaque.
- **Botões:** Anterior, Próxima, Tocar selecionada, Loop, Adicionar no fim/início,
  Subir, Descer e Excluir (com confirmação).
- **Rodapé:** mensagem verde (OK) ou vermelha (ERRO) após cada ação.

## IDE
Também funciona abrindo a pasta `src` como projeto no IntelliJ, Eclipse ou VS Code
(classe principal: `playlist.Main`).
