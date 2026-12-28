# Aula 3 — Projeto final: Sistema de Repositório de TCCs e Artigos

Trabalho **em grupo** da disciplina de POO II: um sistema web para enviar, moderar, buscar e baixar trabalhos acadêmicos (TCCs e artigos em PDF). O grupo escolheu o tema na lista de sugestões do professor ([`material/Sugestões de Projetos POO II.pdf`](material/)).

> **O código completo do sistema não está duplicado aqui.** Ele pertence ao grupo e continua no repositório original, onde está todo o histórico de commits:
> **<https://github.com/rodrigowdson/Sistema-de-Reposit-rio-de-artigos>**
>
> Esta pasta documenta o projeto, registra a participação de Diego e guarda o que é material próprio dele.

## Contexto

| Item | Informação |
|---|---|
| Disciplina | Programação Orientada a Objetos II (4º período) — Engenharia de Software, FANS |
| Professor | Felipe de Paula Oliveira |
| Modalidade | Trabalho em grupo (o repositório pertence a um dos integrantes) |
| Tema | "Sistema de Repositório de TCCs e Artigos", da lista de sugestões de projetos do professor |
| Requisitos sugeridos pelo professor | Upload de PDFs com categorização por curso, ano e orientador; busca textual; download; Spring Boot, Spring Security, armazenamento local estruturado ou AWS S3, banco relacional |

## Conteúdo desta pasta

```
aula-03-projeto-final/
├── README.md
├── material/
│   └── Sugestões de Projetos POO II.pdf          # lista de 9 sugestões do professor, sem alterações
└── contribuicao-diego/
    └── V1__criar_schema_postgresql_versao_inicial.sql   # script de banco criado por Diego (versão original, PostgreSQL)
```

## Sobre o sistema

| Área | Como foi feito |
|---|---|
| Back-end | Java, **Spring Boot 3.4**, Spring Web, **Spring Data JPA**, Bean Validation, Gradle |
| Segurança | **Spring Security** com autenticação por **JWT**; perfis `ADMIN`, `BIBLIOTECARIO`, `PROFESSOR` e `ALUNO` |
| Banco de dados | **MySQL 8** com migrações **Flyway** (`V1__criar_schema.sql`); perfil `local` com H2 para desenvolvimento sem instalar nada |
| Arquivos | PDFs guardados em disco, organizados por ano e curso (`trabalhos/<ano>/<curso>/<uuid>.pdf`); a interface `StorageService` deixa aberta a troca por um bucket S3 |
| Front-end | **Angular 19** com Tailwind CSS |
| Infraestrutura | `docker-compose.yml` para o MySQL local; scripts de implantação e de backup para **AWS EC2** |
| Organização do código | Pacotes `controller`, `service`, `repository` (com `spec` para filtros), `model/{entity,enums}`, `dto`, `exception`, `security`, `storage`, `backup`, `config` — cerca de 65 classes Java |

### Regras de negócio principais

- **Upload**: confere a assinatura `%PDF-` (não confia só na extensão), calcula o **SHA-256** para impedir arquivos duplicados e grava o PDF em disco; se a transação do banco falhar, o PDF órfão é apagado.
- **Moderação por perfil**: envios de `ALUNO` e `PROFESSOR` entram como `PENDENTE`; `ADMIN` e `BIBLIOTECARIO` publicam (`PUBLICADO`) ou arquivam (`ARQUIVADO`). Trabalhos não publicados só aparecem para moderadores e para quem enviou.
- **Busca** com filtros (curso, ano, tipo, orientador, texto) e paginação.
- **Download** com contador e **auditoria** (`download_log`: trabalho, usuário, data/hora e IP).

### Principais endpoints

| Recurso | Rotas |
|---|---|
| `/auth` | `POST /registrar`, `POST /login`, `GET /me` |
| `/trabalhos` | `POST` (multipart, upload), `GET` (busca), `GET /{id}`, `GET /{id}/download`, `GET /meus`, `GET /anos`, `PUT /{id}`, `PATCH /{id}/status`, `DELETE /{id}` |
| `/cursos`, `/orientadores` | CRUD (`PATCH /orientadores/{id}/ativo` ativa ou desativa) |
| `/usuarios` | `PATCH /{id}/perfil`, `PATCH /{id}/ativo` |
| `/backups` | `GET /status`, `GET /historico`, `POST /executar`, `POST /restaurar`, `PUT /config` |

### Modelo de dados

Diagrama derivado do script `V1__criar_schema.sql` atual do repositório do grupo (MySQL). O script foi executado no H2 em modo MySQL e criou as seis tabelas sem erros.

```mermaid
erDiagram
    CURSO ||--o{ TRABALHO : "classifica"
    ORIENTADOR ||--o{ TRABALHO : "orienta"
    USUARIO |o--o{ TRABALHO : "enviou"
    TRABALHO ||--o{ TRABALHO_AUTOR : "tem autores"
    TRABALHO ||--o{ DOWNLOAD_LOG : "registra downloads"
    USUARIO |o--o{ DOWNLOAD_LOG : "baixou"

    CURSO { bigint id PK  varchar nome UK  varchar sigla }
    ORIENTADOR { bigint id PK  varchar nome  varchar email UK  varchar titulacao  boolean ativo }
    USUARIO { bigint id PK  varchar nome  varchar email UK  varchar senha_hash  varchar perfil  boolean ativo  datetime criado_em }
    TRABALHO { bigint id PK  varchar titulo  text resumo  varchar tipo  int ano  varchar status  bigint curso_id FK  bigint orientador_id FK  bigint enviado_por_id FK  varchar arquivo_hash_sha256 UK  bigint total_downloads }
    TRABALHO_AUTOR { bigint trabalho_id PK  varchar nome_autor PK }
    DOWNLOAD_LOG { bigint id PK  bigint trabalho_id FK  bigint usuario_id FK  datetime data_hora  varchar ip_origem }
```

## Participação de Diego

Registrada no histórico do repositório do grupo (10 commits entre 11 e 25/11/2026), o commit de Diego é o
[`0f19481`](https://github.com/rodrigowdson/Sistema-de-Reposit-rio-de-artigos/commit/0f1948188c01d5b62b70ba4e868af0b2e4c46d64) — "correções", de 11/11/2026:

| O que fez | Detalhe |
|---|---|
| **Script do banco de dados** | Criou o `V1__criar_schema.sql` inicial (96 linhas): tabelas `curso`, `orientador`, `usuario`, `trabalho`, `trabalho_autor` e `download_log`, com chaves estrangeiras, restrições `UNIQUE`/`CHECK` (perfil, tipo, status e ano) e índices. Na época o grupo usava **PostgreSQL**; mais tarde migrou para MySQL, e o script atual do repositório é a versão adaptada (ainda hoje, 61 das 100 linhas vêm do commit dele, segundo `git blame`). |
| **Organização das classes** | Moveu `Trabalho`, `TrabalhoRepository` e `TrabalhoService` para os pacotes corretos (`model.entity`, `repository`, `service`). |
| **`TrabalhoService`** | Além de mover a classe, fez ajustes no código do serviço (21 linhas adicionadas e 4 removidas). Hoje o serviço concentra as regras de upload, moderação, busca e download descritas acima. |

A versão original do script de Diego (PostgreSQL) está em [`contribuicao-diego/V1__criar_schema_postgresql_versao_inicial.sql`](contribuicao-diego/V1__criar_schema_postgresql_versao_inicial.sql), exatamente como estava no commit `0f19481`. Ela usa `BIGSERIAL` e um índice funcional `lower(nome_autor)`, que são recursos do PostgreSQL. Para conferir que o resto do script está correto, ele foi executado no H2 em modo PostgreSQL **sem** essa linha do índice funcional (o H2 não suporta índices sobre funções) e criou todas as tabelas sem erros.

## Arquivos do projeto que não foram copiados

O zip entregue (`Sistema-de-Reposit-rio-de-artigos-main.zip`, 64 MB) foi comparado com o repositório do GitHub: é **idêntico** ao último commit (`5b3f50f`, "Conexão com aws"). Por isso, e pelo tamanho, não foi copiado para cá:

- o código-fonte (Java e Angular), os scripts de implantação e o `docker-compose.yml` — estão no repositório do grupo;
- a pasta `target/` (inclusive o `.jar` de cerca de 60 MB e os `.class`), arquivos gerados pela compilação;
- a pasta `livros/` (11 PDFs de TCCs e artigos, com catálogo) e os `.jar` do *wrapper* do Gradle.

## Como rodar o projeto

As instruções completas estão no README do repositório do grupo. Em resumo, para desenvolver sem instalar o MySQL:

```bash
git clone https://github.com/rodrigowdson/Sistema-de-Reposit-rio-de-artigos.git
cd Sistema-de-Reposit-rio-de-artigos
./gradlew bootRun --args='--spring.profiles.active=local'     # API com H2 em memória e arquivos em disco
```

> Este repositório de estudos não executa o sistema do grupo. O que foi verificado aqui foi o script de banco (no H2) e a coerência entre o zip e o repositório original.

## Referências

- Sugestões de projetos do Prof. Felipe de Paula Oliveira (pasta `material/`).
- Repositório do grupo: <https://github.com/rodrigowdson/Sistema-de-Reposit-rio-de-artigos>.
