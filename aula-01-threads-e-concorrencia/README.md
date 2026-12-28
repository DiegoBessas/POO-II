# Aula 1 — Threads e concorrência em Java

Primeira aula de **Programação Orientada a Objetos II**. Apresenta o modelo de execução com várias linhas de execução (*threads*) em Java: o que é uma thread, o ciclo de vida, como criar e sincronizar threads e como coordenar a comunicação entre elas.

## Contexto

| Item | Informação |
|---|---|
| Disciplina | Programação Orientada a Objetos II (4º período) |
| Curso | Engenharia de Software — FANS (Faculdade de Nova Serrana) |
| Professor | Felipe de Paula Oliveira |
| Aluno | Diego |
| Linguagem | Java (testado com o JDK 21) |

## Conteúdo desta pasta

```
aula-01-threads-e-concorrencia/
├── README.md
├── material/                          # material do professor, sem alterações
│   ├── 1 - Threads.pdf                # slides da aula (21 páginas)
│   ├── 3 - Threads e Concorrência em Java.pdf   # lista de exercícios (7 questões)
│   └── Threads de Exemplo/            # ExemploThread, SistemaPedidos, SistemaPedidosLambda, ProcessarPedidoTask, notas_thread.txt
├── anotacoes-do-aluno/                # material de estudo do aluno (resumo e respostas comentadas)
│   ├── 2 - Threads (detalhado).docx
│   └── 4 - Threads e Concorrência em Java - Respostas.docx
├── mao-na-massa-6/
│   └── README.md                      # atividade prática: 17 exercícios, que têm repositório próprio (link no README)
└── testes/
    └── executar_testes.py             # compila e executa os exemplos da aula
```

## Conceitos abordados

| Conceito | Resumo |
|---|---|
| Thread | Fluxo de execução independente dentro de um processo; cada thread tem sua própria pilha e contador de programa, mas compartilha a memória do processo. |
| Execução sequencial × multithread | Com várias threads, tarefas independentes progridem "ao mesmo tempo" (concorrência), e a **ordem das mensagens deixa de ser garantida**. |
| Ciclo de vida | No modelo da aula: *Ready*, *Running*, *Sleeping*, *Blocked*, *Waiting* e *Dead*. No enum oficial `Thread.State`: `NEW`, `RUNNABLE`, `BLOCKED`, `WAITING`, `TIMED_WAITING` e `TERMINATED` (`RUNNABLE` inclui "pronta" e "executando"). |
| Criação | `extends Thread` (herança) × `implements Runnable` (composição, mais flexível); `Runnable` pode ser escrito como expressão lambda. |
| `start()` × `run()` | `start()` cria a nova thread e chama `run()` nela; chamar `run()` diretamente executa na thread atual, sem concorrência. |
| `sleep()` e `join()` | `sleep()` suspende a thread atual por um tempo; `join()` faz a thread chamadora esperar o fim de outra. |
| Condição de corrida | Resultado incorreto quando duas threads leem e escrevem o mesmo dado sem coordenação (ex.: `contador++`). |
| `synchronized` | Garante que só uma thread por vez execute a seção crítica de um objeto (monitor/lock). |
| `wait()`, `notify()`, `notifyAll()` | Coordenação entre threads (padrão produtor–consumidor). |
| `ExecutorService` | Pool de threads: limita quantas tarefas rodam ao mesmo tempo e reaproveita threads. |

## Exemplos da aula (`material/Threads de Exemplo/`)

| Arquivo | O que mostra |
|---|---|
| `ExemploThread.java` | Duas threads (`extends Thread`) contando de 1 a 5 enquanto a `main` termina antes delas. |
| `ProcessarPedidoTask.java` | Tarefa `Runnable` que simula o processamento de um pedido (`Thread.sleep`). |
| `SistemaPedidos.java` | Pool de 3 threads (`Executors.newFixedThreadPool`) processando 10 pedidos (1001 a 1010) com `ProcessarPedidoTask`. |
| `SistemaPedidosLambda.java` | A mesma ideia com `Runnable` escrito como lambda (pedidos 1001 a 1005, `sleep` de 2 s). |
| `notas_thread.txt` | Anotações curtas sobre `extends Thread`, `run()` e `start()`. |

## Lista de exercícios (7 questões) — conferência das respostas

O arquivo `anotacoes-do-aluno/4 - Threads e Concorrência em Java - Respostas.docx` justifica cada item como verdadeiro ou falso, mas não destaca a letra final nas questões objetivas. Pelos próprios veredictos do documento, a alternativa correta de cada questão é:

| Questão | Tipo | Alternativa correta | Ponto central |
|---|---|---|---|
| 1 | Afirmativas I–IV | **b)** I, III e IV | `start()` não executa `run()` na mesma thread (item II é falso). |
| 2 | Múltipla escolha | **b)** | `start()` cria a nova thread; a ordem entre "Executando tarefa..." e "Fim" não é garantida. |
| 3 | Estados (I–IV) | **b)** I, II e IV | Durante o `sleep()` a thread está em `TIMED_WAITING`, não em `RUNNABLE`. |
| 4 | Múltipla escolha | **c)** | `join()` faz a thread **que chama** esperar o término de `t`. |
| 5 | Asserção e razão | **A** | Pilha e contador de programa próprios justificam a concorrência. |
| 6 | Discursiva | — | `start()` é não bloqueante; usar `download.join()` e `relatorio.join()` antes da mensagem final. |
| 7 | Discursiva | — | Condição de corrida em `sacar()`; `join()` não resolve; corrigir com `synchronized`. |

## Atividade prática: Mão na Massa 6

Os **17 exercícios** da atividade têm repositório próprio: **<https://github.com/DiegoBessas/poo2_threads>**. Por isso o código não está duplicado aqui; a pasta [`mao-na-massa-6/`](mao-na-massa-6/) traz um README com o resumo dos exercícios, o resultado dos testes e o que o outro repositório contém.

## Como executar os testes

Requisitos: JDK 17 ou superior e Python 3.8+. A partir desta pasta:

```bash
python3 testes/executar_testes.py             # resumo: uma linha por programa
python3 testes/executar_testes.py --verbose   # inclui a saída de cada programa
```

O script compila os 4 arquivos de `material/Threads de Exemplo/` e executa `ExemploThread`, `SistemaPedidos` e `SistemaPedidosLambda` (leva cerca de 20 segundos, por causa dos `Thread.sleep`). Como a ordem das mensagens varia entre execuções, a verificação confere apenas o que é garantido: as mensagens esperadas e o fim normal do programa.

Resultado da última execução: **4 verificações, 0 falhas** (compilação dos 4 arquivos e execução dos 3 exemplos). Os testes dos 17 exercícios ficam no repositório `poo2_threads`.

## Pontos de atenção

- Os `.docx` e os PDFs foram mantidos exatamente como recebidos (apenas renomeados por Diego com um número de ordem, como `1 - Threads.pdf`).
- Nos exemplos da aula, o cabeçalho de `ExemploThread.java` ainda traz o comentário padrão de um compilador online ("Online Java Compiler"); o arquivo foi mantido sem alteração.
- Para compilar com acentos no caminho, em alguns sistemas é preciso usar o locale UTF-8 (`export LC_ALL=C.UTF-8`); os nomes das pastas deste repositório não têm acentos, para evitar o problema.

## Referências

- DEITEL, Paul; DEITEL, Harvey. *Java: como programar*. 10. ed. São Paulo: Pearson, 2017. (capítulo de multithreading; o livro **não** está neste repositório)
- OAKS, Scott; WONG, Henry. *Java Threads*. Sebastopol: O'Reilly Media, 2004.
- BLOCH, Joshua. *Effective Java*. 2. ed. Upper Saddle River: Addison-Wesley Professional, 2008.
- Slides e lista de exercícios do Prof. Felipe de Paula Oliveira (pasta `material/`).
