# SKILLS.md — Diretrizes para Agentes de IA no Projeto EventIF (`if-campus-connect`)

Este documento é a referência permanente de boas práticas, regras de engenharia e diretrizes operacionais para qualquer agente de IA (ou desenvolvedor) que trabalhe neste repositório.

> **Referência principal:** Todas as decisões de arquitetura, tecnologias, modelo de domínio, requisitos funcionais, regras de negócio, segurança e interface devem seguir rigorosamente a especificação em [`docs/TJW___2026_2___TF.pdf`](docs/TJW___2026_2___TF.pdf). Em caso de dúvida ou conflito, o PDF prevalece.

---

## 1. Contexto Técnico e Arquitetura Obrigatória

Antes de propor ou alterar qualquer código, respeite as restrições tecnológicas do projeto:

- **Linguagem e Framework:** Java 21 + Spring Boot 3.x (Spring Security 6).
- **Renderização:** Spring MVC + Thymeleaf no servidor (SSR). **Não** introduzir SPA, React, Vue, Angular ou APIs REST desnecessárias fora do escopo.
- **Persistência:** Spring Data JPA com Hibernate.
- **Banco de Dados:** PostgreSQL em desenvolvimento/produção (via Docker Compose ou local). **H2 é permitido exclusivamente em testes automatizados** (`src/test/resources/application.properties`, escopo `test` no `pom.xml`).
- **Camadas (RT01):** `controller` → `service` → `repository`.
  - **Controllers** lidam apenas com HTTP, binding de formulários, validação de entrada (`@Valid` + `BindingResult`), `RedirectAttributes` (flash messages) e seleção de views Thymeleaf.
  - **Services** concentram todas as regras de negócio (RN01–RN07), validações de domínio, controle transacional (`@Transactional`) e verificações de propriedade/autorização no servidor (RS05, RS06).
  - **Repositories** estendem `JpaRepository` com consultas derivadas/paginadas conforme necessário (RT02).
- **Segurança (RS01–RS07):**
  - Autenticação via formulário próprio (`SecurityFilterChain` + `UserDetailsService` carregando por `email` + `BCryptPasswordEncoder`).
  - Controle de acesso no servidor por URL e por dono do registro (nunca depender apenas de ocultar botões com `sec:authorize`).
  - Troca de ID na URL por organizador que não é dono do evento deve resultar em `403 Forbidden`.
- **Interface (RI01–RI03):**
  - Layout único com fragments Thymeleaf (cabeçalho, menu e rodapé).
  - Formulários com `th:object` / `th:field` e mensagens de validação por campo (Bean Validation).
  - Mensagens de sucesso/erro via flash attributes (`RedirectAttributes`).

---

## 2. Boas Práticas de Desenvolvimento

- **Respeitar a arquitetura e padrões existentes:** Siga a estrutura de pacotes, convenções de nomenclatura e separação de responsabilidades já estabelecidas no projeto.
- **Simplicidade e legibilidade:** Priorize soluções diretas, claras, coesas e fáceis de manter. Métodos devem ser curtos, com retorno antecipado (*early return*) e baixa profundidade de aninhamento.
- **Sem duplicação nem abstrações prematuras:** Não duplique lógica de negócio ou validação entre métodos/classes; extraia helpers ou serviços apenas quando houver reutilização real, evitando hierarquias ou padrões excessivos sem necessidade.
- **Escopo estrito:** Não modifique arquivos fora do escopo da tarefa solicitada sem justificativa clara. Preserve comentários, configurações e comportamentos existentes que não façam parte do problema.
- **Dependências enxutas:** Não adicione novas dependências ao `pom.xml` sem necessidade real e compatibilidade comprovada com Spring Boot 3.x e com as regras da especificação.
- **Segurança com segredos e Git:** Nunca versione `.env`, senhas reais, chaves privadas ou artefatos gerados (`target/`, `build/`, `.idea/`). Use sempre `.env.example` para documentar variáveis necessárias.

---

## 3. Validação e Testes

- **Executar testes após alterações:** Sempre rode os testes pertinentes (ex.: `./mvnw test`) após qualquer modificação em código ou configuração.
- **Verificar regressões:** Confirme que os testes existentes continuam passando e que a compilação/empacotamento (`./mvnw test-compile` ou `./mvnw test`) ocorre sem erros.
- **Corrigir os próprios erros:** Se uma alteração quebrar testes, build ou comportamento existente, corrija o problema antes de considerar a tarefa concluída.
- **Transparência sobre limitações:** Caso algum teste ou verificação não possa ser executado (por exemplo, falta de banco ativo, Docker indisponível ou dependência externa), informe explicitamente o motivo e o que não pôde ser validado.
- **Proibição de afirmações sem evidência:** Nunca afirme que algo compila, passa nos testes ou funciona em execução sem ter executado a validação correspondente e observado o resultado após a última edição.

---

## 4. Uso Responsável da IA

- **Entender antes de editar:** Leia os arquivos relevantes, o modelo de domínio e o fluxo existente antes de propor ou aplicar mudanças.
- **Não inventar requisitos:** Não crie funcionalidades, campos, rotas, perfis ou comportamentos que não estejam no pedido atual ou na especificação (`docs/TJW___2026_2___TF.pdf`).
- **Não antecipar etapas:** Implemente apenas o que foi solicitado na etapa atual.
- **Compatibilidade arquitetural:** Antes de tomar decisões estruturais importantes, verifique se estão alinhadas com a especificação do trabalho e com a arquitetura em camadas do Spring Boot.
- **Alterações proporcionais:** Prefira mudanças pontuais e cirúrgicas a refatorações amplas quando uma correção ou implementação localizada resolver o problema com segurança.
- **Documentar decisões relevantes:** Registre decisões de configuração, variáveis de ambiente ou ajustes importantes no `README.md` ou em comentários objetivos explicando o *porquê* (não o *o quê*).

---

## 5. Finalização das Tarefas

Ao concluir qualquer tarefa, apresente ao usuário:

1. **Resumo objetivo das alterações:** Liste os arquivos criados, modificados ou removidos e o propósito de cada mudança.
2. **Testes e validações executadas:** Informe os comandos exatos executados (ex.: `./mvnw test`) e os resultados observados (quantidade de testes, falhas, ou build).
3. **Pendências, limitações ou problemas:** Sinalize claramente qualquer item que tenha ficado pendente, não testado ou que exija ação manual.
4. **Honestidade técnica:** Nunca oculte erros, warnings críticos ou falhas, e nunca marque uma tarefa como concluída enquanto houver problemas conhecidos introduzidos pela alteração.

