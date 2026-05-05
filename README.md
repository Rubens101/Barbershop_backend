# Flux Barbearia — API

API REST em **Spring Boot** para agendamentos em barbearia, cadastro de usuários, fidelidade por pontos e cadastro auxiliar (serviços, profissionais, unidades). Estado atual do repositório: **Spring Boot 3.2.5**, **Java 21**, **PostgreSQL**.

Java
Spring Boot
PostgreSQL

---

## Visão geral do fluxo

1. **Infraestrutura**: a aplicação sobe com JPA/Hibernate; o schema é criado ou atualizado conforme as entidades (`spring.jpa.hibernate.ddl-auto=update`).
2. **Dados de apoio** (normalmente criados antes pelos endpoints de cadastro): **unidade**, **serviço**, **profissional** — necessários para montar um agendamento (IDs válidos).
3. **Cliente**: registro em `/api/usuarios/registrar` → login em `/api/auth/login` → recebe **JWT** (`Bearer`).
4. **Agendamento**: `POST /api/agendamentos` com usuário, profissional, serviço, unidade e `dataHora`. O serviço aplica **validadores** (data futura, horário de funcionamento, conflito de horário do profissional), persiste com status `PENDENTE` e devolve `AgendamentoResponseDTO`.
5. **Pós-agendamento**: o cliente lista **só os próprios** agendamentos em `GET /api/agendamentos/meus-agendamentos` (usuário vem do token). Concluir e cancelar usam rotas por `id` (veja *Melhorias sugeridas* quanto a autorização).

```mermaid
flowchart LR
  subgraph public [Rotas públicas]
    R[Registro]
    L[Login]
    SW[Swagger]
  end
  subgraph token [Com JWT]
    A[CRUD agendamento / cadastros]
  end
  R --> L
  L -->|Bearer| A
  SW --> dev[Tela OpenAPI]
```



---

## Stack técnica


| Camada          | Tecnologias                                                                |
| --------------- | -------------------------------------------------------------------------- |
| Web & validação | `spring-boot-starter-web`, `spring-boot-starter-validation`                |
| Persistência    | `spring-boot-starter-data-jpa`, driver **PostgreSQL**                      |
| Segurança       | `spring-boot-starter-security`, JWT (**jjwt** 0.11.5), `BCrypt` para senha |
| Documentação    | **SpringDoc OpenAPI 2.5** (`/swagger-ui.html`, `/v3/api-docs`)             |
| Outros          | **Lombok**                                                                 |


> No `pom.xml` também existe a dependência `com.auth0:java-jwt`; a geração/validação do token no código usa **jjwt** (`TokenService`).

---

## Modelo de domínio (resumo)

- **User** (`users`): nome, email único, senha (hash), whatsapp, aniversário, **pontosFidelidade**. Implementa `UserDetails` (papel fixo `ROLE_USER`).
- **Unidade** (`unidades`): nome, endereço.
- **Servico** (`servicos`): nome, descrição, preço.
- **Profissional** (`profissionais`): nome, cargo.
- **Agendamento** (`agendamentos`): `dataHora`, vínculos com usuário, profissional, serviço, unidade; **status** (`PENDENTE`, `CONCLUIDO`, `CANCELADO`).

Ao **concluir** um agendamento (`POST .../concluir`), o sistema adiciona **10 pontos** de fidelidade ao usuário do agendamento (com proteção para `pontosFidelidade` nulo).

---

## Segurança e JWT

- **Filtro** (`SecurityFilter`): lê o header `Authorization: Bearer <token>`, valida o JWT, carrega o usuário por email e preenche o `SecurityContext`.
- **Token**: HS256, subject = email, expiração **2 horas** (`TokenService`).

### Rotas públicas (sem token)

- `POST /api/auth/login`
- `POST /api/usuarios/registrar`
- `GET /api/usuarios` — lista todos os usuários (**atenção**: hoje está liberado sem autenticação; é um ponto sensível para produção).
- `GET` em documentação Swagger: `/v3/api-docs/`**, `/swagger-ui/**`, `/swagger-ui.html`

### Demais rotas

Exigem **usuário autenticado** (`anyRequest().authenticated()`), inclusive cadastros de serviço/profissional/unidade e operações de agendamento.

---

## Endpoints principais

Base URL local padrão: `http://localhost:8080`.


| Método | Caminho                               | Auth | Descrição                                                                                                     |
| ------ | ------------------------------------- | ---- | ------------------------------------------------------------------------------------------------------------- |
| POST   | `/api/auth/login`                     | Não  | Login; corpo: `email`, `senha`. Resposta: token JWT (`DadosTokenJWT`).                                        |
| POST   | `/api/usuarios/registrar`             | Não  | Cadastro com validação (`DadosCadastroUsuario`).                                                              |
| GET    | `/api/usuarios`                       | Não  | Lista todos os usuários (entidade completa).                                                                  |
| POST   | `/api/usuarios/cadastro`              | Sim  | Alternativa de cadastro recebendo `User` no corpo (`UserController` + `UserService`).                         |
| POST   | `/api/unidade/cadastro`               | Sim  | Cadastra unidade.                                                                                             |
| POST   | `/api/servico/cadastro`               | Sim  | Cadastra serviço.                                                                                             |
| POST   | `/api/profissionais/cadastro`         | Sim  | Cadastra profissional.                                                                                        |
| POST   | `/api/agendamentos`                   | Sim  | Cria agendamento; corpo JSON com ids aninhados (`usuario`, `profissional`, `servico`, `unidade`, `dataHora`). |
| GET    | `/api/agendamentos/meus-agendamentos` | Sim  | Lista agendamentos do **usuário do token**.                                                                   |
| POST   | `/api/agendamentos/{id}/concluir`     | Sim  | Marca como concluído e soma pontos.                                                                           |
| DELETE | `/api/agendamentos/{id}`              | Sim  | Cancela agendamento.                                                                                          |


Documentação interativa: após subir a API, abra **Swagger UI** (por exemplo `http://localhost:8080/swagger-ui.html`).

---

## Regras de negócio dos agendamentos

Validações aplicadas antes de salvar (interface `ValidadorAgendamento`, injeção em lista):

1. **ValidadorDataFutura**: não permite data/hora no passado.
2. **ValidadorHorarioFuncionamento**: rejeita **domingo** e horários fora de **08h–19h** (interpretação por hora do relógio local).
3. **ValidadorConflitoHorario**: verifica sobreposição em janela de ~58 minutos centrada no horário para o mesmo profissional; ignora agendamentos com status `CANCELADO`.

Bean Validation no modelo: `dataHora` com `@NotNull` e `@Future`.

Erros de validação HTTP e regras de negócio são tratados em `GlobalExceptionHandler` (`MethodArgumentNotValidException` → lista de campos; `RuntimeException` → mensagem em `erro`; `EntityNotFoundException` → 404).

---

## Como executar localmente

**Pré-requisitos:** JDK 21, Maven, PostgreSQL.

1. Crie o banco (o nome deve bater com `spring.datasource.url`). No `application.properties` atual do projeto o JDBC aponta para `jdbc:postgresql://localhost:5432/flux_db`.
2. Ajuste usuário e senha do PostgreSQL no mesmo arquivo.
3. **Não commite segredo real**: use variável de ambiente ou perfil para `api.security.token.secret` em produção.
4. Na raiz do projeto:

```bash
mvn spring-boot:run
```

A API escuta na porta padrão **8080** (salvo configuração extra).

---

## Testes e CI

- Testes automatizados atuais: `ApiApplicationTests` apenas verifica **carga do contexto** Spring (`@SpringBootTest`).
- GitHub Actions (`.github/workflows/tests.yml`): em push/PR para `main`/`master`, usa **JDK 21**, **PostgreSQL** como serviço (`flux_db`), executa `mvn test` e um script `**generate_report.py`** que pode atualizar o README (commit pelo bot). Se o script ou o push falharem, vale revisar o workflow no repositório remoto.

---

## Melhorias sugeridas

Estas observações refletem o código neste repositório, não um roadmap oficial.

**Segurança e produto**

- **Secret JWT** em arquivo versionado: mover para variável de ambiente / secrets do provedor; garantir tamanho adequado para HS256.
- `**GET /api/usuarios` público** e retorno da entidade completa (incluindo hash de senha no JSON): restringir a papéis administrativos ou remover da resposta campos sensíveis e usar DTO.
- **Agendamento `POST`**: o corpo pode indicar **qualquer** `usuario.id`; o ideal é que o agendamento seja sempre do usuário autenticado (ou exigir perfil “admin/recepção” para agendar por terceiros).
- `**concluir` / `cancelar`**: qualquer usuário autenticado pode operar qualquer `id`; adicionar checagem de dono (cliente) ou papel (barbeiro/admin) e retornar **403** quando não autorizado.
- **Papéis**: hoje só existe `ROLE_USER`; para barbearia real costuma-se separar CLIENTE, BARBEIRO, ADMIN.

**Consistência e manutenção**

- Dois controllers em `/api/usuarios` (`UsuarioController` e `UserController`): unificar fluxo de cadastro e política de senha (`UserService.salvarUsuario` hoje não criptografa senha).
- **Dependência duplicada de JWT** (Auth0 vs jjwt): remover a não usada para reduzir superfície e confusão.
- **Exceções**: `RuntimeException` genérica no handler pode mascarar bugs e devolver **400** para erros internos; preferir exceções de domínio com códigos HTTP corretos (404, 409 conflito, etc.).
- **Horário de funcionamento**: regras fixas no código; evoluir para configuração por unidade e considerar minutos (ex.: último horário do dia).

**Qualidade**

- **Testes**: adicionar testes unitários dos validadores e testes de integração/web dos fluxos críticos (login, agendamento, conflito).
- **OpenAPI**: configurar esquema de segurança Bearer no SpringDoc para testar rotas protegidas direto no Swagger.

**Documentação e operações**

- Alinhar README com o nome real do banco (`flux_db` vs outros nomes) e com a versão Java (**21**).
- Em produção: desativar `spring.jpa.show-sql` ou redigir logs; avaliar `ddl-auto` diferente de `update`.

---

## Licença e contato

Defina a licença do projeto no repositório. Metadados de contato da API aparecem em `OpenApiConfig` (ex.: email de suporte no Swagger).