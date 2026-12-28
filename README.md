# Programação Orientada a Objetos II

Atividades, exercícios, projetos e material de estudo da disciplina de **Programação Orientada a Objetos II (POO II)** do curso de **Engenharia de Software** da **FANS — Faculdade de Nova Serrana** (Nova Serrana, MG).

## Sobre a disciplina

Disciplina cursada no **4º período**, com o professor **Felipe de Paula Oliveira**. Continua a POO I e leva Java para aplicações de verdade: começa com **threads e concorrência** (sincronização, produtor–consumidor, pools de threads), passa para o desenvolvimento web com **Spring Boot** (API REST, JPA, banco H2, validação, camadas e padrão **DTO**) e termina com um **projeto final em grupo**.

A referência principal de Java citada nos READMEs é DEITEL, Paul; DEITEL, Harvey. *Java: como programar*. Pearson (o livro **não** está neste repositório). Spring Boot não faz parte do livro; para ele valem os roteiros e slides do professor, guardados em cada pasta `material/`.

## Aulas

| Aula | Tema | Conteúdo |
|---|---|---|
| [01](aula-01-threads-e-concorrencia/) | Threads e concorrência | Slides, exemplos da aula, lista de 7 questões com respostas comentadas e a atividade prática **Mão na Massa 6**: [17 exercícios](aula-01-threads-e-concorrencia/mao-na-massa-6/) sobre threads, `Runnable`, `synchronized`, `wait`/`notify`, produtor–consumidor, `ExecutorService`, matrizes, primos e conta bancária. O código dos exercícios tem repositório próprio: [`DiegoBessas/poo2_threads`](https://github.com/DiegoBessas/poo2_threads). |
| [02](aula-02-dto-e-todolist-spring-boot/) | DTO, jornada da requisição e TodoList (Spring Boot) | Teoria (padrão DTO e o caminho de uma requisição HTTP) e o projeto **TodoList** completo: API REST de tarefas (CRUD), JPA/H2, validação, tratamento de erros, DTO + Mapper e front-end em HTML/JS. Traz a versão completa, o projeto como foi entregue em aula, a primeira versão em Maven e um teste da API. |
| [03](aula-03-projeto-final/) | Projeto final: Sistema de Repositório de TCCs e Artigos | Trabalho em grupo (Spring Boot, Spring Security/JWT, MySQL, Angular, AWS EC2). O código fica no [repositório do grupo](https://github.com/rodrigowdson/Sistema-de-Reposit-rio-de-artigos); aqui estão a documentação, o diagrama de dados e a contribuição de Diego. |

## Estrutura

```
POO-II/
├── README.md
├── .gitignore
├── aula-01-threads-e-concorrencia/
│   ├── README.md
│   ├── material/              # slides, lista de exercícios e exemplos da aula (originais)
│   ├── anotacoes-do-aluno/    # resumo da aula e respostas da lista (docx)
│   ├── mao-na-massa-6/        # README: os 17 exercícios têm repositório próprio (poo2_threads)
│   └── testes/                # executar_testes.py (exemplos da aula)
├── aula-02-dto-e-todolist-spring-boot/
│   ├── material/              # slides e roteiros do professor (PDF)
│   ├── anotacoes-do-aluno/    # material de estudo (PDF)
│   ├── resolucao/             # TodoList COMPLETO (roteiro 1 + roteiro 2, DTO aplicado)
│   ├── resolucao-original/    # TodoList como foi entregue em aula
│   ├── versao-inicial-maven/  # primeira versão do projeto (histórico)
│   └── testes/                # ApiSmokeTest.java
└── aula-03-projeto-final/
    ├── material/              # sugestões de projetos do professor
    └── contribuicao-diego/    # script de banco criado por Diego
```

## Como usar

1. **Aula 1 (Threads):** instale o **JDK 17 ou superior** (testado com o OpenJDK 21) e confira com `javac -version`. Os exemplos da aula rodam com `python3 aula-01-threads-e-concorrencia/testes/executar_testes.py` (precisa de Python 3). Os 17 exercícios da Mão na Massa 6 estão no repositório [`poo2_threads`](https://github.com/DiegoBessas/poo2_threads), que traz o seu próprio teste.
2. **Aula 2 (TodoList):** o projeto usa **Spring Boot 4 e Java 25** com **Gradle 9.3.1**; veja o README da pasta para executar, recriar o *wrapper* e rodar o `ApiSmokeTest`.
3. **Aula 3 (projeto final):** siga o README do repositório do grupo (link no README da pasta).
4. Leia o `README.md` de cada aula: traz o contexto, os conceitos, as correções aplicadas, os pontos de atenção e como testar.

## Convenções do repositório

- Uma pasta por aula, nomeada `aula-NN-tema`.
- Material original em `material/`, **sem alterações**. Os projetos em `resolucao/`; quando houve correção, o projeto como foi entregue fica preservado em `resolucao-original/` e as diferenças estão listadas, em tabela, no README da aula.
- O que foi **acrescentado** e não veio do material da aula (testes, READMEs, a versão corrigida do TodoList) está identificado no README correspondente. Os slides, roteiros e PDFs dos professores nunca foram editados.
- Os documentos em `anotacoes-do-aluno/` (resumos e respostas de estudo) são material pessoal do aluno e estão sem alterações. Os arquivos mantêm os nomes dados por Diego, com número de ordem (`1 - Threads.pdf`, `2 - DTO (Data Transfer Object).pdf`, ...).
- Atividades que já têm **repositório próprio** (a Mão na Massa 6 e o projeto final em grupo) não são duplicadas aqui: a pasta correspondente traz um README com o link, o resumo e o que foi verificado.
- Nenhuma senha, chave ou arquivo `.env` é guardado aqui. O TodoList usa apenas um banco H2 em memória, com usuário `sa` e senha vazia (padrão do H2).
- Programas e testes foram executados com o OpenJDK 21. O TodoList foi exercitado com as bibliotecas do Spring Boot 3.4.1, porque o ambiente de preparo não acessava o Maven Central (detalhes no README da aula 2).

## Arquivos que não foram incluídos

Para manter o repositório leve, sem arquivos gerados e sem duplicatas, alguns arquivos recebidos junto com o material **não foram publicados**:

| Arquivo | Motivo |
|---|---|
| `Sistema-de-Reposit-rio-de-artigos-main.zip` (64 MB, aula 3, projeto final) | Idêntico ao repositório do grupo, que é a fonte oficial; inclui `target/` com um `.jar` de ~60 MB e PDFs de TCCs |
| `todolist.zip` e `todolist.7z` (aula 2) | Arquivos compactados duplicados; o conteúdo útil está nas pastas do repositório |
| `target/`, `build/`, `bin/`, `.gradle/`, `.class` | Arquivos gerados pela compilação |
| `.classpath`, `.project`, `.settings/`, `.vscode/` | Metadados de IDE |
| `gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `mvnw`, `.mvn/` | *Wrappers* de build (o `.jar` é binário); recriáveis com `gradle wrapper --gradle-version 9.3.1` |
| `.github/modernize/` (scripts de uma ferramenta de atualização de Java) | Não fazem parte do projeto |
| Os 17 exercícios `Exercicio01.java` a `Exercicio17.java` e o enunciado da Mão na Massa 6 | Já estão no repositório [`poo2_threads`](https://github.com/DiegoBessas/poo2_threads) (arquivos idênticos) |
| Livros em PDF (Deitel, etc.) | Obras protegidas por direitos autorais; são citadas como referência |
