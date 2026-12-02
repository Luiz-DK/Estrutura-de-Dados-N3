#  Gerenciador de Playlist — Lista Duplamente Encadeada (Trabalho Final)
 
[![UniRV](https://img.shields.io/badge/UniRV-Universidade%20de%20Rio%20Verde-red?style=for-the-badge)](#)
[![Disciplina](https://img.shields.io/badge/Disciplina-Estrutura%20de%20Dados%201-blue?style=for-the-badge)](#)
[![Curso](https://img.shields.io/badge/Curso-Engenharia%20de%20Software-orange?style=for-the-badge)](#)
[![Atividade](https://img.shields.io/badge/Atividade-Trabalho%20Final-brightgreen?style=for-the-badge)](#)
[![Estrutura](https://img.shields.io/badge/Estrutura-Lista%20Duplamente%20Encadeada-lightgrey?style=for-the-badge)](#)
[![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=for-the-badge)](#)
 
Este repositório contém o código de uma **Lista Duplamente Encadeada** aplicada a um reprodutor de músicas, uma aplicação desktop desenvolvida como Trabalho Final da disciplina de **Estrutura de Dados 1** da **Universidade de Rio Verde (UniRV)**.

O sistema conta com duas interfaces de interação: uma **Interface Gráfica (GUI)** com visualização dinâmica da estrutura de nós e ponteiros em tempo real, e uma Interface de **Linha de Comando (CLI)** interativa.
 
---
 
##  Contexto Acadêmico
 
- **Instituição:** Universidade de Rio Verde (UniRV) — Campus Rio Verde
- **Curso:** Engenharia de Software (4º Período)
- **Disciplina:** Estrutura de Dados 1
- **Professor:** Vinícius Martinez de Oliveira
- **Conteúdo:** Listas Encadeadas — Lista Duplamente Encadeada (*Doubly Linked List*)
- **Atividade:** Atividade 27 — Trabalho Final: Projeto do Mundo Real com Estruturas de Dados, em equipe (trio)
- **Prazos:** Entrega final (repositório + documentação) e apresentação com demonstração em 03/12/2026 e 07/12/2026
- **Objetivo da Atividade:** Desenvolver uma aplicação do mundo real cuja engenharia seja centralizada em uma estrutura de dados fundamental, implementando manualmente nós, referências e operações, com interface de usuário, documentação (RF, RNF e Manual de Usuário) e controle de versão com Git.
---
 
##  Equipe
 
| Integrante | Matrícula | GitHub |
| ---------- | --------- | ------ |
| Luiz Felipe | `25107SFT077` | [@Luiz-DK](https://github.com/Luiz-DK) |
| Kauã | `25107SFT065` | [@Kauabz1](https://github.com/Kauabz1)  |
| Luiz Antonio | `25107SFT056` | [@luizcunha-go](https://github.com/luizcunha-go) |
 
---
 
##  Solução Proposta: Gerenciador de Playlist (Reprodutor de Mídia)

Um reprodutor de mídia capaz de gerenciar uma fila de reprodução dinâmica, onde cada faixa musical é representada por um nó encadeado aos seus vizinhos anterior e posterior. A aplicação permite inserir músicas no início ou no fim, avançar, retroceder, alternar o modo
de repetição contínua (loop), reordenar faixas e visualizar o estado interno da memória em tempo real.
 
### Problemas que o programa resolve:

- **Navegação bidirecional instantânea:** Permite avançar para a próxima música ou voltar para a faixa anterior em tempo constante `O(1)`, sem precisar percorrer a lista desde o início.
- **Reordenação eficiente:** Facilita subir ou descer músicas na fila de reprodução apenas religando referências entre nós adjacentes, evitando realocação de memória.
- **Inserção flexível nas extremidades:** Possibilita adicionar faixas prioritárias no início (`head`) ou enfileirar no final (`tail`) em `O(1)`.
- **Visualização didática da estrutura:** Exibe graficamente os ponteiros `head`, `tail`, `next`, `prev` e `nil` conforme as operações são executadas.

---
 
## Como a Estrutura Funciona

A estrutura foi implementada manualmente sem o uso de `java.util.LinkedList`, mantendo referências explícitas entre os elementos:

```text
nil ⇄ [head | Faixa #1] ⇄ [Faixa #2] ⇄ [tail | Faixa #3] ⇄ nil
```

- **Nó (`Node`):** Armazena os dados da música (`Track`) e duas referências: `prev` (nó anterior) e `next` (próximo nó).
- **Cabeça (`head`) e Cauda (`tail`):** Ponteiros mantidos pela `DoublyLinkedList` que garantem acesso e inserção direta em ambas as extremidades em `O(1)`.
- **Cursor de Reprodução (`current`):** Mantido pela classe `Player` para indicar qual nó está tocando no momento, ajustando-se automaticamente caso a faixa atual seja excluída ou quando o modo *loop* está ativo.

---
 
##  Critérios da Atividade Atendidos
 
| Critério | Implementação | Status |
| -------- | --------------------------------------- | ------ |
| Implementação manual da estrutura | Classe `DoublyLinkedList` e `Node` com ponteiros `prev` e `next` próprios | ✅ |
| Aplicação do mundo real | Reprodutor de mídia / Gerenciador de playlist | ✅ |
| Inserção nas extremidades | Métodos `insertHead()` e `insertTail()` em `O(1)` | ✅ |
| Remoção ajustando ponteiros | Método `unlink()` e `remove(id)` tratando cabeça, meio, cauda e lista unitária | ✅ |
| Percursos bidirecionais | Métodos `forward()` (`head` → `tail`) e `backward()` (`tail` → `head`) | ✅ |
| Reordenação de elementos | Métodos `moveUp()` e `moveDown()` via troca de nós adjacentes (`swapAdjacent`) | ✅ |
| Interface de Usuário | Modo Gráfico (`Gui` / `StructurePanel` em Swing) e Modo Terminal (`Cli`) | ✅ |
| Tratamento de exceções | Exceção customizada `PlaylistException` impedindo falhas ou estados inválidos | ✅ |
| Testes automatizados | Suíte de testes unitários sem dependências externas na classe `Tests` | ✅ |
| Documentação completa | `README.md` com RF, RNF, estrutura de arquivos e Manual do Usuário | ✅ |
 
> Legenda: 🔄 em desenvolvimento · ✅ concluído. 
  
---
 
##  Tecnologias Utilizadas
 
- Linguagem: Java (JDK 8 ou superior)

- Interface Gráfica: Java Swing / AWT (javax.swing, java.awt)

- Interface Terminal: Java Standard I/O (java.util.Scanner)

- Controle de Versão: Git & GitHub
  
---
 
## Como o Código Está Organizado

| Classe | Pacote | Responsabilidade |
| ------ | ------ | ---------------- |
| `Main` | `playlist` | Ponto de entrada da aplicação; inicia a interface gráfica ou o modo `--cli`. |
| `Node` | `playlist.dlist` | Representa um nó da lista contendo um `Track` e as referências `prev` e `next`. |
| `Track` | `playlist.dlist` | Modelo de dados da faixa musical (ID, título, artista e duração em segundos). |
| `DoublyLinkedList` | `playlist.dlist` | Implementação manual da lista duplamente encadeada e suas operações. |
| `PlaylistException` | `playlist.dlist` | Exceção de domínio para regras de negócio e validações da playlist. |
| `Player` | `playlist.player` | Controla o estado da reprodução, cursor atual (`current`), seleção e modo loop. |
| `Cli` | `playlist.ui` | Interface interativa em modo texto (menu numérico no terminal). |
| `Gui` | `playlist.ui` | Janela principal da interface gráfica em Java Swing. |
| `StructurePanel` | `playlist.ui` | Painel gráfico customizado que desenha os nós, setas `next`/`prev` e tags `head`/`tail`. |
| `Tests` | `playlist.test` | Conjunto de testes automatizados para validar inserção, remoção, movimento e loop. |

---

## Requisitos Funcionais (RF)

| Código | Requisito |
| ------ | --------- |
| **RF01** | Permitir adicionar uma nova faixa (título, artista e duração) no início (`head`) da playlist. |
| **RF02** | Permitir adicionar uma nova faixa (título, artista e duração) no final (`tail`) da playlist. |
| **RF03** | Permitir avançar para a próxima faixa utilizando a referência `next`. |
| **RF04** | Permitir retroceder para a faixa anterior utilizando a referência `prev`. |
| **RF05** | Permitir selecionar e reproduzir diretamente uma faixa específica através do seu ID. |
| **RF06** | Permitir excluir uma faixa pelo ID, ajustando automaticamente o cursor caso seja a faixa atual. |
| **RF07** | Permitir mover uma faixa uma posição acima na ordem de reprodução (`moveUp`). |
| **RF08** | Permitir mover uma faixa uma posição abaixo na ordem de reprodução (`moveDown`). |
| **RF09** | Permitir ativar e desativar o modo de repetição contínua (*Loop*) entre início e fim da lista. |
| **RF10** | Exibir o encadeamento completo da playlist nos dois sentidos (início → fim e fim → início). |

---
 
## Requisitos Não Funcionais (RNF)

| Código | Requisito |
| ------ | --------- |
| **RNF01** | A lista duplamente encadeada deve ser implementada manualmente em Java, sem uso de `java.util.LinkedList`. |
| **RNF02** | Operações de inserção nas extremidades (`insertHead`/`insertTail`) e remoção de nó (`unlink`) devem operar em `O(1)`. |
| **RNF03** | O sistema não deve depender de bibliotecas externas, utilizando apenas a biblioteca padrão do Java (JDK). |
| **RNF04** | Erros de validação e limites de navegação devem ser tratados com mensagens amigáveis sem encerrar o programa. |
| **RNF05** | O sistema deve funcionar tanto em ambiente gráfico (Desktop Swing) quanto em terminal puro (CLI / Headless). |
| **RNF06** | A interface gráfica deve renderizar visualmente os nós, ponteiros bidirecionais e destaque da faixa atual. |
| **RNF07** | O código deve estar organizado em pacotes coesos separando estrutura de dados, regra de negócio e interface. |
| **RNF08** | O projeto deve possuir suíte de testes automatizados cobrindo casos de borda da estrutura de dados. |

---

## Estrutura do Projeto

```text
Estrutura-de-Dados-N3/
├── .gitignore
├── README.md
└── src/
    └── playlist/
        ├── Main.java
        ├── dlist/
        │   ├── DoublyLinkedList.java
        │   ├── Node.java
        │   ├── PlaylistException.java
        │   └── Track.java
        ├── player/
        │   └── Player.java
        ├── test/
        │   └── Tests.java
        └── ui/
            ├── Cli.java
            ├── Gui.java
            └── StructurePanel.java
```

---

## Manual do Usuário

### 1. Pré-requisitos

- **Java Development Kit (JDK)** versão 8 ou superior instalado e configurado no `PATH` do sistema.

### 2. Compilação do Projeto

Abra o terminal na pasta raiz do repositório e execute o comando abaixo para compilar todos os arquivos `.java` para o diretório `out`:

```bash
javac -d out src/playlist/dlist/*.java src/playlist/player/*.java src/playlist/ui/*.java src/playlist/test/*.java src/playlist/Main.java
```

### 3. Execução da Aplicação

#### Modo Interface Gráfica (Padrão)
Para abrir a janela visual com o diagrama da lista duplamente encadeada:

```bash
java -cp out playlist.Main
```

#### Modo Terminal (CLI)
Para utilizar o sistema via menu interativo no console (ou em ambientes sem suporte gráfico):

```bash
java -cp out playlist.Main --cli
```

#### Execução dos Testes Automatizados
Para rodar as verificações de integridade da estrutura de dados e do player:

```bash
java -cp out playlist.test.Tests
```

### 4. Guia de Uso

#### Na Interface Gráfica (GUI):
1. **Adicionar Faixa:** Preencha os campos de **Título**, **Artista** e **Duração (segundos)** e clique em adicionar no **Início** (`head`) ou no **Fim** (`tail`).
2. **Controles de Reprodução:** Utilize os botões **Anterior (`<<`)** e **Próxima (`>>`)** para navegar pelos ponteiros `prev` e `next`. Ative o **Loop** para permitir transição circular entre a última e a primeira faixa.
3. **Gerenciar Ordem e Exclusão:** Selecione uma faixa da lista para **Subir**, **Descer**, **Tocar** ou **Excluir**.
4. **Painel da Estrutura:** Acompanhe na área gráfica os blocos encadeados nos dois sentidos (`Início → fim` e `Fim → início`), com destaque na faixa em reprodução.

#### No Modo Terminal (CLI):
Basta digitar o número correspondente à opção desejada no menu e pressionar `Enter`:
- `1` / `2`: Adiciona uma faixa no fim ou no início da lista.
- `3` / `4`: Avança para a próxima faixa ou retorna para a anterior.
- `5`: Toca uma faixa específica informando seu `#ID`.
- `6`: Exclui uma faixa pelo `#ID`.
- `7` / `8`: Sobe ou desce uma faixa na fila de reprodução.
- `9`: Exibe a representação textual dos ponteiros (`nil ⇄ [#ID Título] ⇄ nil`) nos dois sentidos.
- `10`: Liga ou desliga o modo Loop.
- `0`: Encerra o programa.
