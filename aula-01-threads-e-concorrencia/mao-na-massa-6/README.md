# Mão na Massa 6 — Exercícios de Threads

Atividade prática da Aula 1 de POO II: **17 exercícios** sobre threads em Java, do "Olá, mundo!" em uma thread até problemas clássicos de concorrência (produtor–consumidor, fila de impressão, divisão de trabalho entre threads e conta bancária concorrente).

> **O código desta atividade tem repositório próprio:**
> **<https://github.com/DiegoBessas/poo2_threads>**
>
> Para não duplicar arquivos, os 17 programas, o enunciado e os testes ficam lá. Esta pasta documenta a atividade dentro do contexto da disciplina.

## Contexto

| Item | Informação |
|---|---|
| Disciplina | Programação Orientada a Objetos II (4º período) — Engenharia de Software, FANS |
| Professor | Felipe de Paula Oliveira |
| Aluno | Diego |
| Enunciado | `MaoNaMassa_6_Threads_Java.pdf` (2 páginas, original do professor), no repositório `poo2_threads` |
| Teoria relacionada | [Aula 1 — Threads e concorrência](../README.md) |
| Linguagem | Java; testado com o JDK 21 |

## Exercícios

| Nº | Enunciado (resumo) | Mecanismo principal |
|---|---|---|
| 01 | Thread que imprime "Olá, mundo!" 5 vezes, com 1 s de intervalo | `Thread` + lambda + `sleep` |
| 02 | Classe que estende `Thread` e conta de 1 a 10 | `extends Thread` |
| 03 | `Runnable` que imprime os pares de 0 a 20 | `implements Runnable` |
| 04 | Duas threads com mensagens diferentes | duas threads simultâneas |
| 05 | Iniciar uma thread por `Thread` e por `Runnable` | `extends` × `implements` |
| 06 | Duas threads imprimem números de forma intercalada (A: 1, B: 2, ...) | `synchronized` + `wait`/`notifyAll` |
| 07 | Contador compartilhado entre duas threads, sem condição de corrida | `synchronized` |
| 08 | Thread que conta até 100 e pode ser pausada e retomada | `volatile` + `wait`/`notifyAll` |
| 09 | Produtor–consumidor com `wait()` e `notify()` | buffer com `synchronized` |
| 10 | Fila de impressão: várias threads enviam, uma processa | `BlockingQueue` |
| 11 | Soma de uma grande matriz dividindo o trabalho (4 threads) | somas parciais + `join` |
| 12 | Pool de threads com limite de execuções simultâneas | `ExecutorService` (3 threads) |
| 13 | Ordenar uma matriz com várias threads (uma por linha) | uma thread por linha |
| 14 | Multiplicação de matrizes com várias threads | uma thread por linha do resultado |
| 15 | Soma dos primos até um limite, com várias threads (4 threads) | faixas de números + `join` |
| 16 | Rastreador web simultâneo (simulação, sem rede) | `ExecutorService` (3 threads) |
| 17 | Conta bancária com depósitos e saques simultâneos | `synchronized` |

## Verificação feita

- O repositório `poo2_threads` foi comparado com os arquivos do material da disciplina: os 17 arquivos `.java` e o enunciado em PDF são **idênticos**.
- Os 17 programas compilam e terminam sozinhos (JDK 21). Os resultados que não dependem da ordem das threads foram conferidos: contador sincronizado **200000** (exercício 07), soma da matriz **1000000** (11), soma dos primos até 100000 igual a **454396537** (15), matriz resultado da multiplicação (14), linhas ordenadas (13) e saldo final **750.0** (17).
- O teste automatizado (`testes/executar_testes.py`) e a resolução comentada (`MaoNaMassa6_Threads_Resolucao.md`) foram preparados como atualização do `poo2_threads`; ao rodar na cópia do repositório com a atualização aplicada, deu **17 exercícios, 0 falhas**.

## Pontos de atenção

- **Ordem das mensagens.** Em vários exercícios (04, 08, 09, 10, 12, 16 e 17) a ordem das linhas muda entre execuções; é o comportamento esperado de programas com threads.
- **Data do enunciado.** O PDF do professor traz "Entrega: 07/06/2025"; o texto foi mantido como no original.
- **Nome do slide.** O README do `poo2_threads` cita `Threads_-_Aula_1.pdf`, mas o arquivo do repositório se chama `Threads - Aula 1.pdf` (a atualização proposta corrige isso). Neste repositório os slides estão em [`../material/1 - Threads.pdf`](../material/).

## Referências

- DEITEL, Paul; DEITEL, Harvey. *Java: como programar*. 10. ed. São Paulo: Pearson, 2017. (capítulo de multithreading)
- OAKS, Scott; WONG, Henry. *Java Threads*. Sebastopol: O'Reilly Media, 2004.
- BLOCH, Joshua. *Effective Java*. 2. ed. Addison-Wesley Professional, 2008.
