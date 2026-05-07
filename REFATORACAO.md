# Refatoração Flux Barbearia API — resumo das mudanças

Este documento descreve o que foi alterado nesta entrega, como os fluxos passaram a funcionar e como executar os **testes unitários** novos.

---

## 1. Segurança e dados de usuário

### Antes

- `GET /api/usuarios` era público e devolvia a entidade `User` completa (incluindo hash de senha serializado via getters).
- Existiam `UsuarioController` e `UserController` no mesmo prefixo `/api/usuarios`; um fluxo salvava senha sem BCrypt.

### Depois

- `**UsuarioResponseDTO`**: contém apenas `id`, `nome`, `email`, `pontosFidelidade`.
- `**GET /api/usuarios`**: exige autenticação e `**@PreAuthorize("hasRole('ADMIN')")**`; retorna `List<UsuarioResponseDTO>`.
- **Um único `UsuarioController`**: `POST /api/usuarios/registrar` e `GET /api/usuarios`. O antigo `UserController` foi removido.
- `**UserService**` centraliza persistência:
  - `registrar(DadosCadastroUsuario)` cria sempre perfil `**CLIENTE**` e delega a `**salvar(User)**`, que aplica `**PasswordEncoder**` na senha em texto plano.
  - Em atualização (`id` não nulo), só re-hash se uma nova senha em texto plano for informada.
- Campo `**senha**` em `User` com `**@JsonIgnore**` para não expor em JSON acidentalmente.
- `**pom.xml**`: removida a dependência `**com.auth0:java-jwt**`; tokens continuam com **jjwt**.

### Perfis (`PerfilUsuario`)

Enum persistido na coluna `**perfil`**: `CLIENTE`, `BARBEIRO`, `ADMIN`. O Spring Security recebe `ROLE_<PERFIL>` via `User.getAuthorities()`.

- Registro público (`/registrar`) cria sempre `**CLIENTE`**.
- Para promover um usuário existente a **ADMIN** ou **BARBEIRO** no PostgreSQL (exemplo):

```sql
UPDATE users SET perfil = 'ADMIN' WHERE email = 'seu@email.com';
```

> Se o Hibernate já tiver criado a coluna `perfil` com valores nulos em um banco antigo, execute um `UPDATE` definindo `'CLIENTE'` antes de marcar `NOT NULL`, ou recrie a coluna com `DEFAULT 'CLIENTE'`. Foi adicionado `**@ColumnDefault("'CLIENTE'")**` na entidade para novas instalações/migrações automáticas.

---

## 2. Agendamentos e autorização (JWT + perfis)

### Antes

- O corpo do agendamento podia carregar `usuario.id` arbitrário.
- Qualquer usuário autenticado podia concluir/cancelar qualquer agendamento.

### Depois

- `**AgendamentoRequestDTO**`: apenas `profissionalId`, `servicoId`, `unidadeId`, `dataHora` (validações Bean Validation no DTO). O usuário titular **não** vem do JSON.
- `**POST /api/agendamentos`**: usa `**@AuthenticationPrincipal User`** e o serviço associa o agendamento ao usuário autenticado recarregado do banco.
- `**GET /api/agendamentos**`: lista **todos** os agendamentos (ordenado por data desc); apenas `**ADMIN`** ou `**BARBEIRO`** (`@PreAuthorize("hasAnyRole('ADMIN','BARBEIRO')")`).
- `**GET /api/agendamentos/meus-agendamentos**`: lista agendamentos do **id do token** (histórico do próprio login).
- `**POST /api/agendamentos/{id}/concluir`**: apenas `**ADMIN`** ou `**BARBEIRO**`; credita pontos de fidelidade.
- `**DELETE /api/agendamentos/{id}**`:
  - `**CLIENTE**`: só cancela se o agendamento for **dele**.
  - `**ADMIN`** ou `**BARBEIRO`**: podem cancelar qualquer agendamento (operação da unidade).

Cadastros auxiliares (rotas já existentes):

- `**POST /api/servico/cadastro**`, `**POST /api/profissionais/cadastro**`, `**POST /api/unidade/cadastro**`: `**ADMIN**` ou `**BARBEIRO**`.

---

## 3. Exceções e `GlobalExceptionHandler`

Novas exceções:


| Exceção                              | HTTP                             | Corpo                                                          |
| ------------------------------------ | -------------------------------- | -------------------------------------------------------------- |
| `**RegraNegocioException**`          | **422** (`UNPROCESSABLE_ENTITY`) | `ErroPadraoResponse`: `mensagem`, `ocorridoEm` (`Instant` UTC) |
| `**EntidadeNaoEncontradaException`** | **404**                          | Idem                                                           |
| `EntityNotFoundException` (JPA)      | **404**                          | Idem                                                           |
| `MethodArgumentNotValidException`    | **400**                          | Lista `{ campo, mensagem }` (validação Bean Validation)        |
| `AccessDeniedException`              | **403**                          | Mensagem fixa “Acesso negado.”                                 |


Validadores de agendamento e serviços foram refatorados para lançar `**RegraNegocioException`** ou `**EntidadeNaoEncontradaException`** em vez de `RuntimeException` genérica para esses casos.

---

## 4. Swagger (Bearer JWT)

- `**OpenApiConfig**`: esquema `**bearer-jwt**` (`HTTP`, `scheme=bearer`, `bearerFormat=JWT`) e **requisito global de segurança**, gerando o botão **Authorize** no Swagger UI.
- `**POST /api/auth/login`** e `**POST /api/usuarios/registrar`**: anotação `**@Operation(security = {})**` para **não** exigir Bearer nessas operações.

---

## 5. Docker

Na raiz do projeto:

- `**Dockerfile`**: build Maven multi-stage e execução com JRE 21.
- `**docker-compose.yml`**: serviço `**postgres**` (healthcheck) e serviço `**api**` com variáveis:
  - `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
  - `API_SECURITY_TOKEN_SECRET` (sobrescreva com `JWT_SECRET` no host ao rodar `docker compose`).

Exemplo:

```bash
docker compose up --build
```

Defina um segredo forte (≥ 32 caracteres recomendado para HS256), por exemplo:

```bash
set JWT_SECRET=uma-chave-bem-longa-com-no-minimo-trinta-e-dois-caracteres
docker compose up --build
```

---

## 6. Testes automatizados

### O que existe hoje


| Teste                                   | O que valida                                                                                                                   |
| --------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| `**ApiApplicationTests**`               | Sobe o contexto Spring (integração; requer PostgreSQL conforme `application.properties`).                                      |
| `**ValidadorDataFuturaTest**`           | Data no **passado** → `**RegraNegocioException`**. Data no **futuro** → não lança.                                             |
| `**ValidadorHorarioFuncionamentoTest`** | **Domingo** (ex.: `2026-05-03`) → `**RegraNegocioException`**. Dia útil em horário válido → não lança.                         |
| `**ValidadorConflitoHorarioTest`**      | Repositório retorna conflito → `**RegraNegocioException**`. Sem conflito → não lança (**Mockito** no `AgendamentoRepository`). |


### Como rodar

Na raiz do repositório (Windows PowerShell):

```powershell
.\mvnw.cmd test
```

Ou, com Maven instalado:

```bash
mvn test
```

Os testes dos **validadores** são **puros** (JUnit 5 + Mockito onde há dependência) e **não** exigem banco. O teste de **contexto** (`ApiApplicationTests`) continua dependendo do PostgreSQL configurado em `application.properties`.

---

## 7. Arquivos principais tocados

- `pom.xml` — remoção Auth0 JWT.
- `application.properties` — variáveis de ambiente para datasource e segredo JWT.
- `User.java` — `perfil`, `@JsonIgnore` em senha, `@ColumnDefault` para `CLIENTE`.
- `UserService.java`, `UsuarioController.java` — fluxo unificado e DTO de resposta.
- `AgendamentoRequestDTO.java`, `AgendamentoService.java`, `AgendamentoController.java`.
- `ServicoController.java`, `ProfissionalController.java`, `UnidadeController.java` — `@PreAuthorize`.
- `SecurityConfig.java` — `@EnableMethodSecurity`, remoção de `GET /usuarios` público.
- `OpenApiConfig.java` — Bearer global + descrição.
- `GlobalExceptionHandler.java`, `RegraNegocioException`, `EntidadeNaoEncontradaException`, `ErroPadraoResponse`.
- Validadores em `services/validacoes/*.java`.
- `Dockerfile`, `docker-compose.yml`, `.dockerignore`.
- Testes em `src/test/java/.../validacoes/`.

---

## 8. Contrato da API de criação de agendamento (novo corpo)

Exemplo de JSON para `**POST /api/agendamentos`** (com Bearer do **próprio** cliente):

```json
{
  "profissionalId": 1,
  "servicoId": 1,
  "unidadeId": 1,
  "dataHora": "2026-06-15T14:30:00"
}
```

Qualquer campo `usuario` antigo no cliente deve ser **ignorado**; o servidor usa apenas o usuário do JWT.