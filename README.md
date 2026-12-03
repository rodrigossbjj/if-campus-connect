# EventIF — `if-campus-connect`

> Sistema web para divulgação de eventos acadêmicos, inscrições em atividades, controle de presença e emissão de certificados do **IFCE – Campus Fortaleza**.

Desenvolvido na disciplina **Tópicos em Java para a Web** (2026.2), o **EventIF** centraliza a jornada de quem participa, organiza e administra semanas de curso, congressos e jornadas acadêmicas em uma aplicação monolítica renderizada no servidor.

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
- **Banco de dados:** PostgreSQL 16 (execução) com migrações Flyway e H2 em memória (exclusivo para testes)
- **Frontend:** Thymeleaf + Bootstrap 5.3.3
- **Build:** Maven 3.9+ (via wrapper `./mvnw` incluso)
- **Containerização:** Docker e Docker Compose

### Pré-requisitos

- **Com Docker (recomendado):** Docker 24+ e Docker Compose v2+ (`docker compose`)
- **Sem Docker (execução local):** JDK 21, Maven 3.9+ (ou `./mvnw`) e PostgreSQL 16 (ou compatível)

---

## Como executar o projeto

### Opção 1: Subindo tudo com Docker (recomendado)

1. Crie o arquivo `.env` a partir do modelo:
   ```bash
   cp .env.example .env
   ```
2. Na raiz do projeto, suba a aplicação e o banco PostgreSQL 16:
   ```bash
   docker compose up --build
   ```
   O Compose inicia o PostgreSQL 16 (aguardando o `healthcheck`), compila a aplicação e sobe o servidor Spring Boot.
3. Acesse no navegador:
   - `http://localhost:8080`
4. Para encerrar os serviços:
   ```bash
   docker compose down
   ```
   Para encerrar e remover também o volume do banco de dados:
   ```bash
   docker compose down -v
   ```

### Opção 2: Executando localmente (sem Docker para a aplicação)

1. **Banco de dados:** certifique-se de que o PostgreSQL 16 está rodando na porta `5432` com o usuário e banco `eventif`:
   ```sql
   CREATE USER eventif WITH PASSWORD 'eventif';
   CREATE DATABASE eventif OWNER eventif;
   ```
   *(Alternativamente, você pode subir apenas o banco via Docker com `docker compose up -d db`.)*
2. **Variáveis de ambiente:** os padrões de [`application.properties`](src/main/resources/application.properties) já apontam para `jdbc:postgresql://localhost:5432/eventif` com usuário `eventif` e senha `eventif`. Caso use outros valores, exporte as variáveis ou crie o `.env`.
3. **Inicie a aplicação com o Maven Wrapper:**
   ```bash
   ./mvnw spring-boot:run
   ```
4. Acesse `http://localhost:8080`.

### Rodando os testes

Os testes utilizam H2 em memória configurado em [`src/test/resources/application.properties`](src/test/resources/application.properties), não exigindo PostgreSQL ativo. Para executar toda a suíte:

```bash
./mvnw test
```

---

## Variáveis de ambiente

Todas as configurações sensíveis ou dependentes de ambiente estão documentadas em [`.env.example`](.env.example):

| Variável | Descrição | Padrão (`application.properties` / `.env.example`) | Valor no `docker-compose.yaml` |
|---|---|---|---|
| `POSTGRES_DB` | Nome do banco PostgreSQL | `eventif` | `eventif` |
| `POSTGRES_USER` | Usuário do PostgreSQL | `eventif` | `eventif` |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL | `eventif` | `eventif` |
| `POSTGRES_PORT` | Porta exposta do PostgreSQL | `5432` | `${POSTGRES_PORT:-5432}:5432` |
| `SERVER_PORT` | Porta HTTP da aplicação | `8080` | `8080` |
| `SPRING_DATASOURCE_URL` | URL JDBC da aplicação | `jdbc:postgresql://localhost:5432/eventif` | `jdbc:postgresql://db:5432/${POSTGRES_DB:-eventif}` |
| `SPRING_DATASOURCE_USERNAME` | Usuário JDBC | `eventif` | `${POSTGRES_USER:-eventif}` |
| `SPRING_DATASOURCE_PASSWORD` | Senha JDBC | `eventif` | `${POSTGRES_PASSWORD:-eventif}` |

---

## Usuários de teste (carga inicial)

Na primeira inicialização, o [`DataInitializer`](src/main/java/io/github/rodrigossbjj/if_campus_connect/config/DataInitializer.java) cria automaticamente os perfis (via Flyway em `V2__seed_perfis.sql`), 2 categorias, 2 eventos publicados com atividades e um usuário para cada perfil:

| Perfil | E-mail | Senha |
|---|---|---|
| Administrador (`ROLE_ADMIN`) | `admin@ifce.edu.br` | `admin123` |
| Organizador (`ROLE_ORGANIZADOR`) | `organizador@ifce.edu.br` | `org123` |
| Participante (`ROLE_PARTICIPANTE`) | `participante@ifce.edu.br` | `part123` |

---

## Estrutura do projeto

Pacote base: `io.github.rodrigossbjj.if_campus_connect`

A aplicação adota arquitetura em camadas (`controller` → `service` → `repository`), mantendo regras de negócio e validações de acesso exclusivamente na camada de serviço e configuração de segurança:

- `config` — Configuração do Spring Security 6 (`SecurityConfig`) e carga inicial idempotente (`DataInitializer`)
- `security` — `CustomUserDetailsService` para autenticação por e-mail normalizado
- `controller` — Controladores Spring MVC por área (`HomePublicaController`, `AuthController`, `ParticipanteController`, `OrganizadorController`, `AdminController`)
- `dto` — Objetos de formulário e transferência com Bean Validation (`CadastroUsuarioForm`, `EventoForm`, `AtividadeForm`, `CategoriaForm`, `CertificadoDto`)
- `model` — Entidades JPA e enums do domínio (`Usuario`, `Perfil`, `Categoria`, `Evento`, `Atividade`, `Inscricao`, `StatusEvento`, `TipoAtividade`)
- `repository` — Interfaces Spring Data JPA com consultas derivadas, `@EntityGraph` e paginação
- `service` — Camada transacional com todas as regras de negócio e verificações de propriedade (`service.exception` para `RegraNegocioException` e `RecursoNaoEncontradoException`)

---

## Funcionalidades e regras de negócio

### Funcionalidades por perfil

- **Público:** listagem paginada de eventos `PUBLICADO` com filtro por categoria, visualização de detalhes/atividades com vagas restantes, login por formulário próprio e autocadastro de participante (`ROLE_PARTICIPANTE`).
- **Participante:** inscrição em atividades, cancelamento de inscrição antes do início, acompanhamento em *Minhas inscrições* (com indicação de presença) e emissão de certificado imprimível.
- **Organizador (`/organizador/**`):** CRUD de eventos próprios (criados em `RASCUNHO`), publicação e encerramento de eventos, CRUD de atividades do evento, listagem de inscritos e registro de presença via checkboxes.
- **Administrador (`/admin/**`):** CRUD de categorias (impedindo exclusão se houver eventos vinculados) e listagem de usuários com concessão/remoção do perfil `ROLE_ORGANIZADOR`.

### Regras de negócio e segurança atendidas

- **RN01:** Unicidade de e-mail (normalizado em minúsculas) no cadastro.
- **RN02:** Validação de datas/horários (`dataFim >= dataInicio` no evento; `fim > inicio` e dentro do período do evento na atividade).
- **RN03:** Inscrições permitidas apenas em atividades de eventos com status `PUBLICADO`.
- **RN04:** Impedimento de inscrição duplicada na mesma atividade (com restrição única no banco e verificação no serviço).
- **RN05:** Bloqueio de inscrição quando as vagas da atividade estão esgotadas.
- **RN06:** Cancelamento de inscrição permitido apenas antes do início da atividade.
- **RN07:** Emissão de certificado condicionada ao status `ENCERRADO` do evento e à presença registrada em ao menos uma atividade.
- **RS01–RS07:** `SecurityFilterChain`, `UserDetailsService` por e-mail, senhas com `BCryptPasswordEncoder`, proteção por URL (`/organizador/**`, `/admin/**`), verificação de propriedade no servidor (HTTP `403` com página dedicada) e menus condicionais com `sec:authorize`.

---

## Extras e status atual

- **Status obrigatório:** Todos os requisitos obrigatórios (`RF01–RF14`, `RN01–RN07`, `RS01–RS07`, `RI01–RI03`, `RT01–RT05`) implementados e validados com Docker + PostgreSQL 16 e testes automatizados.
- **EX02 — Implementado:** Impedir inscrição em atividades com horários sobrepostos (`InscricaoService.validarConflitoHorario`).
- **EX04 — Implementado:** Suíte de testes automatizados com JUnit 5 + H2 + MockMvc (`ServiceBusinessRulesTest`, `RepositoryIntegrationTest`, `SecurityConfigTest`, `WebFlowIntegrationTest` e `IfCampusConnectApplicationTests`), cobrindo `RN01–RN07`, `EX02`, repositórios e segurança.
- **EX01 (Lista de espera) — Não implementado.**
- **EX03 (Certificado em PDF gerado no servidor) — Não implementado** (o sistema disponibiliza certificado em HTML estilizado pronto para impressão/salvar como PDF pelo navegador).
