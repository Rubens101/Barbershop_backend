# Flux Barbearia API

API REST para **agendamento em barbearias**, com **autenticação JWT**, **perfis (RBAC)**, **pontos de fidelidade** e **automações** (lembretes simulados e cancelamento por atraso). Projeto pensado para **portfólio** e evolução incremental.

---

## Visão geral

O **Flux Barbearia** centraliza o fluxo entre **cliente**, **equipe** e **unidade**:

- Cliente **registra-se**, **autentica-se**, consulta **catálogo** (unidades, serviços, profissionais) e **cria agendamentos** vinculados ao próprio usuário do token.
- Perfis **ADMIN** e **BARBEIRO** gerenciam cadastros, visualizam a agenda geral e **concluem** atendimentos (gerando **pontos de fidelidade**).
- Um **job agendado** (a cada minuto) simula **notificações** antes do horário e aplica **cancelamento automático** quando o cliente não comparece após a tolerância configurada — **sem apagar registros**, preservando histórico e métricas.

---

## Problemas que o projeto endereça


| Dor                               | Como a API ajuda                                                              |
| --------------------------------- | ----------------------------------------------------------------------------- |
| Agendamento informal (WhatsApp)   | Estado explícito do agendamento + validações de conflito e horário            |
| Quem pode fazer o quê             | RBAC com Spring Security + regras em `SecurityConfig` e serviços              |
| No-show / atraso                  | Status `CANCELADO_COM_TAXA`/`CANCELADO_POR_ATRASO` + débito em `saldoDevedor` |
| Escalabilidade em listagens       | `Pageable` + DTO de projeção (`AgendamentoResumoDTO`) nas listas paginadas    |
| Integridade ao “apagar” cadastros | Soft delete (`ativo`) em catálogo quando há vínculos com agendamentos         |


---

## Fluxo do projeto (RBAC, fidelidade, automação)

### Papéis


| Perfil   | Spring Security | Uso típico                                                                       |
| -------- | --------------- | -------------------------------------------------------------------------------- |
| Cliente  | `ROLE_CLIENTE`  | Agenda, vê catálogo autenticado, lista **seus** agendamentos (paginado)          |
| Barbeiro | `ROLE_BARBEIRO` | Cadastra itens de catálogo, vê agenda geral, conclui atendimentos                |
| Admin    | `ROLE_ADMIN`    | Tudo acima + lista usuários, exclusões restritas (`DELETE` em catálogo/usuários) |


O registro público (`POST /api/usuarios/registrar`) cria sempre **CLIENTE**. Promoção de perfil é feita no banco (ou futura tela admin).

### Fidelidade

Ao **concluir** um agendamento (`POST /api/agendamentos/{id}/concluir`), o sistema credita **10 pontos** ao usuário titular (com proteção para `null`).

Clientes também acumulam um **saldo devedor** (`User.saldoDevedor`) em cenários de **cancelamento tardio** ou **no-show** conforme a política de cancelamento (ver abaixo).

### Automação (resumo)

- **Lembretes:** agendamentos `PENDENTE` com início nos próximos **30 minutos** disparam log simulado nos marcos **~30, ~20 e ~10 minutos** antes (execução **a cada 1 minuto**).
- **No-show / atraso:** agendamentos `PENDENTE` cuja `dataHora` é **anterior a (agora − 30 minutos)** passam a `CANCELADO_COM_TAXA`, debitando **50% do valor do serviço** no `saldoDevedor` do usuário, com log detalhado.

Detalhes técnicos: `**DOC_AUTOMACAO.md`**.

---

## Stack técnica

- **Java 21**
- **Spring Boot 3.2.x** (Web, Data JPA, Validation, Security)
- **PostgreSQL**
- **JWT** (jjwt)
- **SpringDoc OpenAPI** (Swagger UI + Bearer)
- **Maven** (wrapper: `mvnw` / `mvnw.cmd`)
- **Lombok**

---

## Como executar localmente

### Pré-requisitos

- **JDK 21**
- **PostgreSQL** em execução
- Opcional: **Docker** (há `Dockerfile` e `docker-compose.yml` na raiz)

### 1. Clonar

```bash
git clone <url-do-repositorio>
cd Barbershop-api
```

### 2. Banco de dados

Crie um banco (ex.: `flux_db`) e um usuário com permissão. O JDBC padrão está em `src/main/resources/application.properties`:

- `SPRING_DATASOURCE_URL` (default `jdbc:postgresql://localhost:5432/flux_db`)
- `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD`

Em desenvolvimento, `spring.jpa.hibernate.ddl-auto=update` ajusta o schema (não use assim em produção sem migrações versionadas).

### 3. Segredo JWT

Defina uma chave forte (mínimo recomendado para HS256: **32+ caracteres**):

```bash
# Windows PowerShell (exemplo)
$env:API_SECURITY_TOKEN_SECRET="sua-chave-com-pelo-menos-trinta-e-dois-caracteres!!"
```

Ou edite o default em `application.properties` apenas em máquina local (não commite segredo real).

### 4. Subir a API

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

A API sobe em `**http://localhost:8080**` (salvo configuração extra).

### 5. Documentação interativa

Abra o **Swagger UI**, em geral:

`http://localhost:8080/swagger-ui.html`

Use **Authorize** e informe `Bearer <token>` retornado pelo login.

---

## Roteiro de teste (Swagger ou Postman)

1. **Registrar cliente** — `POST /api/usuarios/registrar` (público) com nome, email, senha.
2. **Login** — `POST /api/auth/login` → copie o **JWT**.
3. **Authorize** no Swagger com `Bearer <token>`.
4. **(Admin/Barbeiro)** Cadastre **unidade**, **serviço**, **profissional** (rotas de cadastro exigem perfil adequado).
5. **Catálogo (autenticado)** — `GET /api/unidade`, `/api/servico`, `/api/profissionais` para obter os **ids**.
6. **Criar agendamento** — `POST /api/agendamentos` com:
   - `servicoId`, `unidadeId`, `dataHora` (futura, em **intervalos de 30 minutos** e dentro do horário comercial: seg–sáb 08h–20h, dom 08h–12h);
   - opcionalmente `profissionalId`; se nulo/omitido, o sistema aloca **automaticamente o primeiro barbeiro livre** para aquele horário.
7. **Listar “meus”** — `GET /api/agendamentos/meus-agendamentos?page=0&size=20&sort=dataHora,desc`.
8. **(Admin/Barbeiro)** **Listar todos** — `GET /api/agendamentos?page=0&size=20`.
9. **Concluir** — `POST /api/agendamentos/{id}/concluir` e confira pontos no usuário.
10. **Cancelar (com motivo)** — `DELETE /api/agendamentos/{id}` com corpo JSON:

    ```json
    {
      "motivoCancelamento": "Preciso reagendar"
    }
    ```

    - Se o cancelamento ocorrer **até 1h antes** do horário de início, o status vai para `CANCELADO` **sem taxa**.
    - Se ocorrer **com menos de 1h** de antecedência, o status vai para `CANCELADO_COM_TAXA` e o usuário passa a dever **50%** do valor do serviço (`User.saldoDevedor`).
11. **Recuperar senha** — `POST /api/auth/recuperar-senha` com `{ "email": "seu@email" }`.
    - Gera uma senha temporária, salva encriptada (BCrypt) e registra a **senha em texto puro** apenas no **log do servidor** (para uso em ambiente de desenvolvimento).

Para exercitar **automação**, suba a API com agendamento `PENDENTE` no passado (>30 min): após até **1 minuto**, o status deve ir para `**CANCELADO_COM_TAXA`** (veja logs, `saldoDevedor` do usuário e tabela `agendamentos`).

---

## Paginação e projeção

As listas de agendamentos retornam `**Page<AgendamentoResumoDTO>**` (campos essenciais). Parâmetros típicos:

- `page` (0-based), `size`, `sort` (ex.: `sort=dataHora,desc`)

Limites padrão/máximos: `spring.data.web.pageable.*` em `application.properties`.

---

## Documentação adicional


| Arquivo                     | Conteúdo                                    |
| --------------------------- | ------------------------------------------- |
| `DOC_AUTOMACAO.md`          | Lembretes, cancelamento por atraso, índices |
| `IMPLEMENTACAO_CATALOGO.md` | Catálogo, DTOs, RBAC de leitura             |
| `FINAL_CHECKLIST.md`        | Matriz de `DELETE` e validações             |
| `REFATORACAO.md`            | Histórico de refatorações anteriores        |
| `limpeza_dados.sql`         | Script opcional de saneamento no PostgreSQL |


---

## Melhorias futuras sugeridas

- **Flyway/Liquibase** e remoção de `ddl-auto=update` em produção.
- **Filas** (RabbitMQ/Kafka) para notificações reais a partir dos mesmos marcos do job.
- **Observabilidade**: métricas (Micrometer), tracing, dashboards de no-show.
- **Testcontainers** para CI sem PostgreSQL local.
- **Rate limiting** no login e política de refresh token.

---

## Licença

Defina a licença no repositório (ex.: MIT) conforme a intenção do autor.