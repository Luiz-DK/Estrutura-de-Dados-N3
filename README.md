<<<<<<< HEAD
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
=======
#  Lista Duplamente Encadeada (Trabalho Final Acadêmico)
 
[![UniRV](https://img.shields.io/badge/UniRV-Universidade%20de%20Rio%20Verde-red?style=for-the-badge)](#)
[![Disciplina](https://img.shields.io/badge/Disciplina-Estrutura%20de%20Dados%201-blue?style=for-the-badge)](#)
[![Curso](https://img.shields.io/badge/Curso-Engenharia%20de%20Software-orange?style=for-the-badge)](#)
[![Atividade](https://img.shields.io/badge/Atividade-Trabalho%20Final-brightgreen?style=for-the-badge)](#)
[![Estrutura](https://img.shields.io/badge/Estrutura-Lista%20Duplamente%20Encadeada-lightgrey?style=for-the-badge)](#)
[![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=for-the-badge)](#)
 
Este repositório contém o código do **[xxx]**, uma aplicação desktop desenvolvida como Trabalho Final da disciplina de **Estrutura de Dados 1** da **Universidade de Rio Verde (UniRV)**.
 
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
 
##  Solução Proposta: [xxx]
 

 
###  Problemas que o programa resolve:
 

---
 
## 🔗 Como a Estrutura Funciona
 
---
 
##  Critérios da Atividade Atendidos
 
| Critério | Implementação | Status |
| -------- | --------------------------------------- | ------ |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
| | | 🔄 |
 
> Legenda: 🔄 em desenvolvimento · ✅ concluído. Atualize o status e o badge de **Status** conforme cada item for finalizado.
 
---
 
##  Tecnologias Utilizadas
 

---
 
##  Como o Código Está Organizado
 
| Classe | Pacote | Responsabilidade |
| ------ | ------ | ---------------- |
|  |  |  |
|  |  |  |
|  |  |  |
|  |  |  |
|  |  |  |
 
---
 
##  Requisitos Funcionais (RF)
 
| Código | Requisito |
| ------ | --------- |
| **RF01** |  |
| **RF02** |  |
| **RF03** |  |
| **RF04** |  |
| **RF05** |  |
| **RF06** |  |
| **RF07** |  |
| **RF08** |  |
| **RF09** |  |
| **RF10** |  |
 
---
 
##  Requisitos Não Funcionais (RNF)
 
| Código | Requisito |
| ------ | --------- |
| **RNF01** |  |
| **RNF02** |  |
| **RNF03** |  |
| **RNF04** |  |
| **RNF05** |  |
| **RNF06** |  |
| **RNF07** |  |
| **RNF08** |  |
 
---
>>>>>>> c79ef74a0d55a997cd3411f85e7b7bd6246fec44
