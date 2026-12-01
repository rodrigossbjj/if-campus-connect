# EventIF — `if-campus-connect`

> Sistema web para divulgação de eventos acadêmicos, inscrições em atividades, controle de presença e emissão de certificados do **IFCE – Campus Fortaleza**.

Desenvolvido na disciplina **Tópicos em Java para a Web** (2026.2), o **EventIF** nasce para centralizar a jornada de quem participa, organiza e administra semanas de curso, congressos e jornadas acadêmicas em uma interface simples, segura e renderizada no servidor.

---

## Autoria

- **Rodrigo Sousa** ([@rodrigossbjj](https://github.com/rodrigossbjj))

## Vídeo explicativo

- **Link:** https://www.youtube.com/watch?v=bHN-IfTW6PM

---

## Stack e pré-requisitos

O projeto segue integralmente a especificação da disciplina em [`docs/TJW___2026_2___TF.pdf`](docs/TJW___2026_2___TF.pdf):

- **Linguagem:** Java 21
- **Framework:** Spring Boot 3.3.4 (Spring Web MVC, Thymeleaf, Spring Data JPA, Spring Security 6, Bean Validation)
- **Banco de dados:** PostgreSQL 16 (execução) e H2 em memória (exclusivo para testes)
- **Build:** Maven (via `./mvnw`)
- **Containerização:** Docker e Docker Compose

### O que você precisa ter instalado

- **Com Docker (recomendado):** Docker + Docker Compose
- **Sem Docker (local):** JDK 21 + PostgreSQL 16 (ou compatível) em execução

---

## Como executar o projeto

### Opção 1: Subindo tudo com Docker (recomendado)

1. Crie o arquivo `.env` a partir do modelo:
   ```bash
   cp .env.example .env
   ```
2. Suba a aplicação e o banco PostgreSQL:
   ```bash
   docker compose up --build
   ```
3. Acesse no navegador:
   - `http://localhost:8080`

### Opção 2: Executando localmente (sem Docker)

1. Certifique-se de que o PostgreSQL está rodando com o banco `eventif` criado (ou ajuste as credenciais no `.env` / variáveis de ambiente).
2. Inicie a aplicação com o Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Acesse `http://localhost:8080`.

### Rodando os testes

```bash
./mvnw test
```

Os testes utilizam H2 em memória configurado em [`src/test/resources/application.properties`](src/test/resources/application.properties), sem depender de banco externo.

---

## Variáveis de ambiente

Todas as configurações sensíveis ou dependentes de ambiente ficam documentadas em [`.env.example`](.env.example):

| Variável | Descrição | Padrão |
|---|---|---|
| `POSTGRES_DB` | Nome do banco PostgreSQL | `eventif` |
| `POSTGRES_USER` | Usuário do PostgreSQL | `eventif` |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL | `eventif` |
| `POSTGRES_PORT` | Porta exposta do PostgreSQL | `5432` |
| `SERVER_PORT` | Porta HTTP da aplicação | `8080` |
| `SPRING_DATASOURCE_URL` | URL JDBC da aplicação | `jdbc:postgresql://localhost:5432/eventif` |
| `SPRING_DATASOURCE_USERNAME` | Usuário JDBC | `eventif` |
| `SPRING_DATASOURCE_PASSWORD` | Senha JDBC | `eventif` |

---

## Usuários de teste

A aplicação cria automaticamente na subida ([`DataInitializer`](src/main/java/io/github/rodrigossbjj/if_campus_connect/config/DataInitializer.java)) um usuário para cada perfil, além de 2 categorias e 2 eventos publicados com atividades:

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador (`ROLE_ADMIN`) | `admin@ifce.edu.br` | `admin123` |
| Organizador (`ROLE_ORGANIZADOR`) | `organizador@ifce.edu.br` | `org123` |
| Participante (`ROLE_PARTICIPANTE`) | `participante@ifce.edu.br` | `part123` |

---

## Estrutura do projeto

Pacote base: `io.github.rodrigossbjj.if_campus_connect`

A aplicação adota arquitetura em camadas (`controller` → `service` → `repository`), mantendo regras de negócio e validações de acesso exclusivamente na camada de serviço e configuração de segurança:

- `model` — Entidades JPA e enums do domínio (`Usuario`, `Perfil`, `Categoria`, `Evento`, `Atividade`, `Inscricao`, `StatusEvento`, `TipoAtividade`)
- `repository` — Interfaces Spring Data JPA (consultas derivadas, `@EntityGraph` e paginação)
- `service` — Regras de negócio, validações de domínio e controle de propriedade (`service.exception` para exceções de negócio)
- `controller` — Controladores Spring MVC retornando templates Thymeleaf
- `config` — Configuração do Spring Security 6 (`SecurityConfig`) e carga inicial de dados (`DataInitializer`)
- `security` — `CustomUserDetailsService` para autenticação por e-mail
- `dto` — Objetos de formulário e transferência com Bean Validation

---

## Extras e status atual

- **Status:** Todos os requisitos obrigatórios (`RF01–RF14`, `RN01–RN07`, `RS01–RS07`, `RI01–RI03`, `RT01–RT05`) implementados e validados com Docker + PostgreSQL 16 e testes automatizados.
- **Extras implementados (até 1,0 ponto):**
  - **EX02:** Impedir inscrição em atividades com horários sobrepostos (`InscricaoService.validarConflitoHorario`).
  - **EX04:** Testes automatizados (JUnit) das regras de negócio (`ServiceBusinessRulesTest`, cobrindo `RN01–RN07` e `EX02`).
