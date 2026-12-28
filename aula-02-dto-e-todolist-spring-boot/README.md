# Aula 2 — DTO, a jornada da requisição e o projeto TodoList (Spring Boot)

Esta aula junta a **teoria** (o padrão **DTO** e o caminho de uma requisição HTTP) e a **prática** do Laboratório de Programação: o projeto **TodoList**, uma API REST de tarefas (CRUD completo) feita com **Spring Boot**, **Spring Data JPA** e banco **H2 em memória**, com validação, tratamento global de erros, **DTO + Mapper** e um pequeno front-end em HTML/JavaScript que consome a API.

O TodoList é **um único projeto individual, construído em duas etapas** pelos dois roteiros do professor: o primeiro cria a API (camadas, H2, CRUD) e o segundo (*Implementação de DTO*) faz o controller trocar a entidade pelo DTO. A pasta [`resolucao/`](resolucao/todolist/) traz a **versão completa**, com as duas etapas concluídas; o projeto como foi entregue em aula, com a segunda etapa incompleta, fica preservado em [`resolucao-original/`](resolucao-original/todolist/).

## Contexto

| Item | Informação |
|---|---|
| Disciplina | Programação Orientada a Objetos II (4º período) — Laboratório de Programação, Engenharia de Software, FANS |
| Professor | Felipe de Paula Oliveira |
| Aluno | Diego |
| Roteiros | `4 - ROTEIRO (SPRING BOOT + GRADLE [GROOVY]).pdf` e `5 - ROTEIRO 2 - IMPLEMENTAÇÃO DE DTO.pdf` (o segundo traz internamente o título "Roteiro Aula 6" e a data 14/04/2026) |
| Tecnologias | Java, Spring Boot (Web MVC, Data JPA, Validation), H2, Gradle (Groovy) |
| Build do projeto | `build.gradle`: Spring Boot **4.0.3**, Java **25** (toolchain), Gradle **9.3.1** |

## Conteúdo desta pasta

```
aula-02-dto-e-todolist-spring-boot/
├── README.md
├── material/                       # slides e roteiros do professor (PDF), sem alterações
│   ├── 2 - DTO (Data Transfer Object).pdf
│   ├── 3 - A Jornada da Requisição.pdf
│   ├── 4 - ROTEIRO (SPRING BOOT + GRADLE [GROOVY]).pdf
│   └── 5 - ROTEIRO 2 - IMPLEMENTAÇÃO DE DTO.pdf
├── anotacoes-do-aluno/
│   └── 1 - Projeto TodoList.pdf    # material de estudo sobre o projeto (ver "Pontos de atenção")
├── resolucao/
│   └── todolist/                   # VERSÃO COMPLETA: roteiro 1 + roteiro 2 (controller falando só com o DTO)
├── resolucao-original/
│   └── todolist/                   # projeto Gradle exatamente como entregue (DTO e Mapper criados, mas ainda sem uso no controller)
├── versao-inicial-maven/
│   └── todolist/                   # primeira versão do projeto (Maven), preservada como histórico
└── testes/
    └── ApiSmokeTest.java           # teste da API REST, sem dependências externas
```

Cada projeto contém `build.gradle` (ou `pom.xml`), `settings.gradle` e `src/` (`main/java/com/todolist/{model,repository,service,controller,dto,mapper,exception,frontend}`, `main/resources/application.properties`, `test/`).

## Teoria da aula

Os dois decks de slides do professor (`material/`) preparam a prática.

### DTO — Data Transfer Object

| Tópico | Resumo |
|---|---|
| Definição | Padrão de projeto que agrupa vários campos em um único objeto para transportar dados entre camadas (ou entre sistemas). |
| Características | Objeto "burro" (só atributos, construtores e getters/setters, sem regra de negócio); **contrato de dados** entre quem envia e quem recebe; independência entre as entidades do banco e a interface do usuário. |
| Por que usar | **Segurança** (não expor campos sensíveis da entidade, como `senha_hash`), **performance** (menos chamadas e menos dados na rede), **desacoplamento** (o banco pode mudar sem quebrar o cliente). |
| Quatro pilares (com × sem DTO) | 1) exposição de dados; 2) flexibilidade e manutenção (renomear uma coluna não quebra o cliente); 3) tráfego de rede (resumos, como `ProdutoResumoDTO`); 4) complexidade do código (mais classes, porém responsabilidades separadas: a entidade cuida do banco, o DTO cuida da comunicação). |

### A jornada da requisição

Fluxo de um `POST` de uma tarefa, em uma aplicação Spring Boot com API REST:

| Etapa | O que acontece |
|---|---|
| 1. Navegador | O JavaScript usa a **Fetch API** (`fetch`, devolve uma `Promise`) para enviar `GET`, `POST`, `PUT` ou `DELETE` com cabeçalhos e corpo JSON. |
| 2. Tomcat | Servidor web embutido que aceita a conexão HTTP e a entrega ao `DispatcherServlet`. |
| 3. `DispatcherServlet` | *Front Controller* do Spring MVC: intercepta as requisições e as encaminha. |
| 4. `HandlerMapping` | Associa URL + método HTTP ao método do controller (`@RequestMapping`, `@PostMapping`, `@GetMapping`). |
| 5. Controller | Recebe a requisição; o Jackson converte o JSON em objeto Java (`@RequestBody`); aplica validações básicas. |
| 6. Service | Regras de negócio, processamento e transações. |
| 7. Repository | `JpaRepository` (`save`, `findById`, `findAll`, `deleteById`), *query methods* por convenção de nome e `@Query`. |
| 8. Banco (H2) | Executa o `INSERT`/`SELECT`/`UPDATE`/`DELETE`; banco leve, em memória ou em arquivo. |
| 9. Volta | O resultado percorre o caminho inverso: entidade → service → controller (serializa em JSON) → `DispatcherServlet` → Tomcat → navegador. |

Problemas comuns citados na aula: **CORS** (frontend e backend em portas/domínios diferentes; resolvido com `@CrossOrigin` ou `WebMvcConfigurer`), URL do `fetch` sem o protocolo (`http://`), cabeçalhos `Content-Type`/`Accept` diferentes de `application/json`, **erro 406 Not Acceptable**, problemas de serialização do Jackson e servidor fora da porta esperada.

## Arquitetura em camadas

```
Navegador / Postman  ──JSON──▶  TaskController  ──▶  TaskService  ──▶  TaskRepository  ──▶  H2
      ▲                          (@RestController)    (@Service)       (@Repository,        (tabela TASK)
      └──────────JSON────────────  TaskDTO ◀── TaskMapper ──▶ Task (@Entity)  JpaRepository)
```

| Camada | Classe | Papel |
|---|---|---|
| Model | `Task` (`@Entity`) | Tabela `TASK`: `id` (gerado pelo banco), `titulo` (3 a 100 caracteres, obrigatório), `descricao` (até 255), `concluida`. |
| Repository | `TaskRepository` | `interface ... extends JpaRepository<Task, Long>`: `save`, `findAll`, `findById`, `existsById`, `deleteById` prontos, sem SQL. |
| Service | `TaskService` | Intermedia o controller e o repositório; injeção de dependência pelo construtor. |
| Controller | `TaskController` | Endpoints REST em `/tasks`. |
| DTO | `TaskDTO` | Objeto de transporte (`id`, `titulo`, `descricao`, `concluida`) que o cliente vê. |
| Mapper | `TaskMapper` | Tradutor `Task` ⇄ `TaskDTO` (`toDTO`, `toEntity`). |
| Exceção | `GlobalExceptionHandler` (`@ControllerAdvice`) | Erros de validação viram `400 Bad Request` com um JSON `campo → mensagem`. |
| Front-end | `frontend/index.html`, `script.js`, `style.css` | Lista, cria, marca como concluída e exclui tarefas usando `fetch` em `http://localhost:8080/tasks`. |

## Endpoints

| Método | URL | Corpo | Respostas |
|---|---|---|---|
| `POST` | `/tasks` | `{"titulo": "...", "descricao": "...", "concluida": false}` | `200` com a tarefa criada; `400` se inválida |
| `GET` | `/tasks` | — | `200` com a lista |
| `GET` | `/tasks/{id}` | — | `200` ou `404` |
| `PUT` | `/tasks/{id}` | igual ao `POST` | `200` (mantém o `id`), `400` ou `404` |
| `DELETE` | `/tasks/{id}` | — | `204 No Content` ou `404` |

Console do H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:todolistdb`, usuário `sa`, senha vazia; confira `SELECT * FROM TASK;`).

## O que mudou entre `resolucao-original/` e `resolucao/` (a versão completa)

O segundo roteiro (*Implementação de DTO*) pede (passos 4, 5 e 6) que o controller deixe de expor a entidade `Task` e passe a trabalhar com `TaskDTO` por meio do `TaskMapper`. No projeto entregue, `TaskDTO` e `TaskMapper` já existiam, mas **nenhum outro arquivo os usava**: o `TaskController` continuava recebendo e devolvendo `Task`. A pasta `resolucao/` conclui esse passo e é, portanto, a **versão completa do projeto**; o original foi mantido sem alterações.

| Arquivo | Alteração |
|---|---|
| `controller/TaskController.java` | `POST`, `GET /tasks`, `GET /tasks/{id}` e `PUT` passam a receber/devolver `TaskDTO`, convertendo com `TaskMapper`. `DELETE` não muda. |
| `dto/TaskDTO.java` | Recebeu as mesmas regras de validação da entidade (`@NotBlank`, `@Size`), porque agora é o DTO que o `@Valid` valida. Sem isso, o controller com DTO aceitaria títulos vazios. |
| Demais arquivos | Sem alterações (`Task`, `TaskMapper`, `TaskService`, `TaskRepository`, `GlobalExceptionHandler`, front-end, `build.gradle`, `application.properties`). |

**Efeito prático, comprovado no teste:** com a entidade exposta, um `POST` que traga um `id` no corpo (ex.: `{"id": 999, "titulo": "..."}`) resulta em **erro 500**, pois o JPA tenta atualizar um registro que não existe. Com o DTO, o `TaskMapper.toEntity` ignora o `id` enviado pelo cliente e o banco gera o seu próprio — é exatamente o "contrato de dados" descrito na Aula 2.

## Como executar

Requisitos: **JDK 25** (o `build.gradle` fixa essa versão) e **Gradle 9.3.1**.

```bash
cd resolucao/todolist
gradle bootRun                       # sobe em http://localhost:8080
```

O projeto original tinha o *Gradle Wrapper* (`gradlew`); ele **não foi incluído** neste repositório (o `gradle-wrapper.jar` é binário). Para recriá-lo com o Gradle instalado: `gradle wrapper --gradle-version 9.3.1`; depois use `./gradlew bootRun` (Linux/macOS) ou `gradlew bootRun` (Windows). A IDE (Eclipse/STS, IntelliJ) também importa a pasta como projeto Gradle.

Para abrir o front-end, abra `src/main/java/com/todolist/frontend/index.html` no navegador com a API rodando (o `@CrossOrigin(origins = "*")` do controller permite isso).

## Como testar

Com a API rodando e o banco **recém-iniciado** (o teste espera que o primeiro registro tenha `id` 1):

```bash
java testes/ApiSmokeTest.java                         # usa http://localhost:8080
java testes/ApiSmokeTest.java http://localhost:8081   # se a porta for outra
```

O teste usa apenas o `HttpClient` do Java (sem bibliotecas), faz 18 verificações — criação, listagem, busca, atualização, exclusão, validação (título vazio ou curto, descrição longa), `404` e o caso do `id` enviado pelo cliente — e termina com código 0 se tudo passar. Para repetir, reinicie a aplicação (o H2 é em memória).

### Resultados obtidos

| Versão | Verificações aprovadas | Observação |
|---|---|---|
| `resolucao-original/` (Gradle) | 17 de 18 | CRUD, validação e `404` corretos; falha apenas no `POST` com `id` no corpo (`500`). |
| `resolucao/` (Gradle, com DTO) | **18 de 18** | O `id` enviado é ignorado e o servidor gera o seu. |
| `versao-inicial-maven/` | — (ver abaixo) | CRUD funciona, mas **não valida** nada. |

> **Como foi testado.** O ambiente em que este repositório foi preparado não alcança o Maven Central nem o Gradle Plugin Portal, então **o `build.gradle` (Spring Boot 4.0.3 / Java 25) não foi executado**. O código-fonte foi compilado com o JDK 21 contra as bibliotecas do Spring Boot **3.4.1** (Spring MVC 6.2, Hibernate 6.6, H2 2.3) e a API foi exercitada de verdade com `ApiSmokeTest`. O código usa apenas `jakarta.*` e anotações do Spring Web/Data JPA, que são as mesmas nas duas versões; ainda assim, vale rodar `gradle bootRun` e o teste na sua máquina. O teste `TodolistApplicationTests` (`contextLoads`) depende das bibliotecas de teste do Spring Boot (JUnit e `@SpringBootTest`), que não estavam disponíveis, e também não foi executado aqui.

## A primeira versão (Maven)

A pasta solta `todolist/` do material (e o `todolist.zip`) era um projeto **Maven**, e não Gradle como pede o roteiro e como diz o nome da pasta. O projeto **Gradle** completo estava dentro do `todolist.7z`; é a partir dele que foram montadas `resolucao-original/` e `resolucao/`. A primeira versão foi mantida em `versao-inicial-maven/` como histórico da evolução. Principais diferenças:

| Aspecto | `versao-inicial-maven/` | `resolucao-original/` (Gradle) |
|---|---|---|
| Build | `pom.xml` (parent `spring-boot-starter-parent` 4.1.2, Java 25, com Actuator) | `build.gradle` (Spring Boot 4.0.3, Java 25, com Validation) |
| Pacotes | tudo em `com.todolist.todolist` | `model`, `repository`, `service`, `controller`, `dto`, `mapper`, `exception`, `frontend` |
| Campos de `Task` | `title`, `description`, `completed` (inglês) | `titulo`, `descricao`, `concluida` (como no roteiro) |
| Validação | **inativa**: `Valid.java` é uma anotação vazia criada no próprio projeto, usada no lugar de `jakarta.validation.Valid`; um `POST` com título vazio devolve `200` | ativa (`jakarta.validation`), devolve `400` com a mensagem do campo |
| Porta | `8081` | `8080` (padrão; a linha `server.port` está comentada) |
| DTO, Mapper, tratamento de exceções, front-end | não tem | tem |

Na versão Maven, os testes manuais (POST, GET, PUT, DELETE, `404`) funcionaram como esperado, exceto a validação. Ela está aqui como registro e **não foi corrigida**.

## Pontos de atenção

- **`anotacoes-do-aluno/1 - Projeto TodoList.pdf`** é um documento de estudo sobre o projeto (21 páginas, título interno "POO2_TodoList_SpringBoot_Aulas", com o nome original `Aula 2.pdf`), **não** um slide do professor. Foi escrito com base na versão Maven (menciona a porta 8081 e problemas como o `@Valid` vazio) e está mantido como foi recebido; algumas informações dele não valem para a versão Gradle.
- **Front-end.** Os arquivos `index.html`, `script.js` e `style.css` ficam em `src/main/java/.../frontend/`, e não em `src/main/resources/static/`; por isso o Spring **não** os serve (acessar `/index.html` na API dá `404`). Eles funcionam abrindo o HTML direto no navegador. O endereço da API está fixo em `http://localhost:8080/tasks` (`script.js`).
- **Mensagem de validação do título vazio.** Um título vazio viola `@NotBlank` e `@Size(min = 3)` ao mesmo tempo; o `GlobalExceptionHandler` guarda uma mensagem por campo (`Map<String, String>`), então a resposta `400` traz **uma das duas** ("O título é obrigatório" ou "O título deve ter entre 3 e 100 caracteres") e a escolhida pode variar entre execuções. O comportamento é inofensivo, mas o teste aceita as duas mensagens por esse motivo.
- **`@CrossOrigin(origins = "*")`** libera qualquer origem; é adequado para estudo, mas deve ser restringido em um sistema real.
- **Duplicidade de validação.** Na versão completa, as regras de validação existem na entidade e no DTO. Os slides de DTO observam que misturar regras de tela e de banco "suja" a entidade; uma evolução natural seria deixar as regras só no DTO.
- **`POST` devolve `200`** (o roteiro aceita `200` ou `201`). Retornar `201 Created` com o cabeçalho `Location` seria mais fiel ao REST.
- **Dependências e IDE.** O projeto usa Spring Boot 4 e Java 25; versões mais antigas do JDK ou da IDE podem não abrir o projeto.

## Arquivos não incluídos (de propósito)

Para manter o repositório limpo e sem arquivos gerados, **não** foram copiados:

- `todolist.zip` e `todolist.7z` — arquivos compactados duplicados; o conteúdo útil está nas pastas deste repositório;
- pastas geradas pela compilação e pelo Gradle/Maven: `build/`, `bin/`, `.gradle/`, `target/` (inclusive os `.class` e relatórios de teste);
- metadados da IDE: `.classpath`, `.project`, `.settings/` (Eclipse) e `.vscode/`;
- *wrappers* de build (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`, `mvnw`, `.mvn/`), `.gitattributes` e `HELP.md` (texto padrão do Spring Initializr);
- a pasta `.github/modernize/` (scripts de uma ferramenta de atualização de Java, que não fazem parte do projeto).

## Referências

- Roteiros e slides do Prof. Felipe de Paula Oliveira (pasta `material/`).
- Spring Boot — documentação de referência (spring.io/projects/spring-boot).
- DEITEL, Paul; DEITEL, Harvey. *Java: como programar*. 10. ed. São Paulo: Pearson, 2017. (fundamentos de Java; Spring e DTO não fazem parte do livro)
