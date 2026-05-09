# Flux Barbearia - API

API REST para gestão de agenda de barbearia, com foco em regras reais de operação:
**conflito de horários**, **no-show**, **cancelamento com taxa**, **RBAC com JWT** e **soft delete**.

Este README foi sincronizado com a implementação atual do código (`controllers`, `services`, `validators`, `security` e `jobs`).

---

## Visão Executiva (para recrutador)

O projeto resolve uma dor comum de pequenos negócios: a agenda “manual” (WhatsApp/planilha) que causa:

- overbooking de profissional;
- perdas por no-show;
- pouca rastreabilidade de cancelamentos;
- dificuldade de governança de acesso por perfil.

Com a API, o ciclo do agendamento fica rastreável, auditável e orientado a regra de negócio.

---

## Como a API ajuda (valor técnico + produto)

| Problema real | Solução implementada | Resultado prático |
| --- | --- | --- |
| Conflito de horários | Validação de sobreposição por intervalo (`IntervaloAgendamento`) + busca de agenda ativa por profissional | Evita overbooking e melhora previsibilidade |
| No-show / cancelamento tardio | Política de taxa (50%) com status `CANCELADO_COM_TAXA` + débito em `saldoDevedor` | Mitiga prejuízo operacional |
| Falta de disciplina de horário | Regras de funcionamento + slots de 30 min + pausa de almoço por barbeiro | Agenda consistente com rotina da equipe |
| Acesso sem governança | JWT + papéis `ADMIN`, `BARBEIRO`, `CLIENTE` em `SecurityConfig` e `@PreAuthorize` | Menor risco de operação indevida |
| Exclusão com perda de histórico | Soft delete (`ativo`) em usuários e catálogo | Integridade histórica preservada |
| Volume em listagens | Paginação + projeção (`AgendamentoResumoDTO`) | Respostas mais leves e escaláveis |

---

## Destaques de engenharia (Clean Code e SOLID)

- **SRP (Single Responsibility)**: separação clara entre camadas:
  - `controllers` orquestram HTTP;
  - `services` concentram regras de negócio;
  - `repositories` isolam acesso a dados;
  - `validacoes` encapsulam regras de agenda.
- **OCP (Open/Closed)**: cadeia de validadores de agendamento via interface `ValidadorAgendamento` + `@Order`; novas regras podem ser adicionadas sem reescrever o serviço principal.
- **DIP (Dependency Inversion)**: serviços dependem de abstrações do Spring Data (repositórios), favorecendo testabilidade.
- **Código orientado a caso real**:
  - snapshot de duração no agendamento (`duracaoMinutosSnapshot`) para manter consistência histórica;
  - automação de no-show independente da interação do cliente.

---

## Stack e justificativa de escolhas

- **Java 21**: recursos modernos da linguagem e base estável para backend corporativo.
- **Spring Boot 3.2.x**: produtividade, padrão de mercado e ecossistema robusto.
- **Spring Security + JWT**: autenticação stateless e RBAC consistente.
- **Spring Data JPA (Hibernate)**: persistência orientada a domínio e consultas tipadas.
- **PostgreSQL**: confiabilidade transacional para regras de agenda.
- **SpringDoc/OpenAPI**: documentação interativa para acelerar avaliação técnica.
- **JUnit 5 + Spring Boot Test + H2 (test profile)**: cobertura de regras críticas sem depender de infraestrutura externa em testes.

---

## Regras de negócio (sincronizadas com o código)

### Perfis

| Perfil | Papel no sistema |
| --- | --- |
| `CLIENTE` | Agenda, consulta catálogo autenticado, lista seus agendamentos e cancela os próprios |
| `BARBEIRO` | Cadastra catálogo e atua na operação da agenda |
| `ADMIN` | Controle administrativo completo (incluindo deletes lógicos e visão global) |

### Agendamento

- **Intervalos fixos**: apenas slots de 30 minutos (`08:00`, `08:30`, ...).
- **Funcionamento**:
  - segunda a sábado: `08:00` às `20:00`;
  - domingo: `08:00` às `12:00`.
- **Pausa por profissional**: padrão `12:00`–`13:00` (configurável no cadastro de profissional).
- **Sem preferência de profissional**: se `profissionalId` for `null`, o sistema escolhe automaticamente o primeiro barbeiro ativo e livre no horário.

### Cancelamento e cobrança

- Endpoint exige **motivo obrigatório**.
- Cliente com cancelamento **>= 60 min** de antecedência: `CANCELADO` (sem taxa).
- Cliente com cancelamento **< 60 min**: `CANCELADO_COM_TAXA` + débito de **50%** do preço do serviço em `User.saldoDevedor`.
- Admin pode cancelar qualquer agendamento e aplica `CANCELADO`.

### Fidelidade

- Ao concluir (`POST /api/agendamentos/{id}/concluir`), o cliente recebe **+10 pontos**.

### Automação (job agendado)

- Executa a cada **1 minuto**.
- Gera lembretes simulados em log nos marcos aproximados de **30/20/10 minutos** antes do atendimento.
- Marca no-show/atraso em lote:
  - `PENDENTE` com início anterior a `agora - 30 min` -> `CANCELADO_COM_TAXA` + atualização de `saldoDevedor`.

---

## Fluxo visual — ciclo de vida do agendamento

```mermaid
stateDiagram-v2
    [*] --> PENDENTE : criação válida
    PENDENTE --> CONCLUIDO : concluir atendimento
    PENDENTE --> CANCELADO : cancelamento >= 1h (cliente) / cancelamento admin
    PENDENTE --> CANCELADO_COM_TAXA : cancelamento < 1h (cliente)
    PENDENTE --> CANCELADO_COM_TAXA : job no-show (agora - 30min)
    CONCLUIDO --> [*]
    CANCELADO --> [*]
    CANCELADO_COM_TAXA --> [*]
```

---

## Segurança e autorização (resumo prático)

- Rotas públicas:
  - `POST /api/auth/login`
  - `POST /api/auth/recuperar-senha`
  - `POST /api/usuarios/registrar`
- Catálogo (`GET`): autenticado.
- Cadastro de catálogo (`POST /cadastro`): `ADMIN` ou `BARBEIRO`.
- Deletes de usuário/catálogo: `ADMIN`.
- Listagem global de agendamentos e conclusão: `ADMIN` ou `BARBEIRO`.

> Critério de conta habilitada: `User.isEnabled()` depende exclusivamente de `ativo = true`.

---

## Como executar localmente

### Pré-requisitos

- JDK 21
- PostgreSQL em execução
- (Opcional) Docker

### Setup

1. Clone o repositório.
2. Configure banco (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).
3. Configure segredo JWT (`API_SECURITY_TOKEN_SECRET`, mínimo recomendado 32+ caracteres).
4. Rode:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## Guia de Exploração (Passo a Passo)

### 1) Autenticação inicial

1. Faça login como admin seeded:
   - email: `admin@flux.com`
   - senha: `123456`
2. Copie o token retornado e autorize no Swagger com `Bearer <token>`.

> Observação: cliente de teste pode ser criado via `POST /api/usuarios/registrar`.

### 2) Monte o catálogo base

Com token `ADMIN` (ou `BARBEIRO` nas rotas permitidas):

1. `POST /api/unidade/cadastro`
2. `POST /api/servico/cadastro`
3. `POST /api/profissionais/cadastro`

Depois consulte os IDs em:

- `GET /api/unidade`
- `GET /api/servico`
- `GET /api/profissionais`

### 3) Crie agendamento como cliente

1. Registre cliente em `POST /api/usuarios/registrar`.
2. Faça login com o cliente.
3. Chame `POST /api/agendamentos`:
   - `servicoId`, `unidadeId`, `dataHora` obrigatórios;
   - `profissionalId` opcional (`null` para modo sem preferência).

### 4) Teste regras de agenda

- Tente horário fora da janela de funcionamento.
- Tente minuto fora de múltiplo de 30.
- Tente horário que sobreponha pausa do profissional.
- Tente conflito com agendamento já existente.

### 5) Teste paginação (GET paginado)

A API aceita paginação por query string:

- `page` (base 0)
- `size`
- `sort`

Exemplos:

- `GET /api/agendamentos?page=0&size=20&sort=dataHora,desc`
- `GET /api/agendamentos/meus-agendamentos?page=0&size=10&sort=dataHora,asc`

### 6) Teste conclusão e fidelidade

- Chame `POST /api/agendamentos/{id}/concluir`.
- Verifique incremento de `pontosFidelidade` do usuário titular (+10).

### 7) Teste cancelamento com e sem taxa

Use `DELETE /api/agendamentos/{id}` com:

```json
{
  "motivoCancelamento": "Mudança de planos"
}
```

- Cancelar com >= 60 min: status `CANCELADO`.
- Cancelar com < 60 min: status `CANCELADO_COM_TAXA` e débito em `saldoDevedor`.

### 8) Valide automação de no-show

Opção A (rápida, banco):

1. Crie agendamento `PENDENTE`.
2. Ajuste `data_hora` para mais de 30 min no passado no banco.
3. Aguarde até 1 minuto.

Opção B (natural):

- Aguarde execução do scheduler.

Validação:

- status migra para `CANCELADO_COM_TAXA`;
- `saldoDevedor` é atualizado;
- logs exibem eventos `[AUTOMAÇÃO]` e `[TAXA NO-SHOW]`.

---

## Qualidade e testes automatizados

Cobertura atual inclui:

- testes unitários de validações (`data futura`, `conflito`, `horário`);
- teste de integração para:
  - soft delete de serviço com vínculo de agendamento;
  - cancelamento com menos de 1h e aplicação de taxa.

Comando:

```powershell
.\mvnw.cmd test
```

## Próximos passos técnicos (roadmap)

- migrações versionadas com Flyway/Liquibase;
- observabilidade (metrics + tracing);
- integração real de notificações (fila/event-driven);
- endurecimento de segurança (rate limiting, rotação de segredo/token policies);
- CI com cobertura e quality gate.