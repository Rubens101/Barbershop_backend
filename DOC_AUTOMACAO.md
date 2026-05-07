# Automação de agendamentos — lembretes e cancelamento por atraso

Este documento descreve como as regras de **30 minutos** (lembretes e tolerância) foram implementadas no código.

---

## 1. Agendamento (`AgendamentoTaskService`)

- A classe é um `@Service` com um método anotado por `**@Scheduled(fixedRate = 60_000)`**, ou seja, a rotina roda a cada 1 minuto (60 000 ms), desde que `**@EnableScheduling`** esteja ativo na `ApiApplication`.
- O mesmo método está anotado com `**@Transactional**` para que a consulta de lembretes e o `UPDATE` em massa do cancelamento compartilhem um contexto transacional adequado (incluindo `@Modifying` no repositório).

### 1.1 Lembretes (simulado via log)

**Objetivo:** avisar o cliente nos marcos **30, 20 e 10 minutos** antes do horário marcado (`dataHora`), sem integração externa (e-mail/SMS): apenas `**Logger`** com prefixo `[NOTIFICAÇÃO SIMULADA]`.

**Seleção no banco:**

- Consulta `findPendentesProximos(agora, agora + 30 minutos)` retorna agendamentos `**PENDENTE`** cuja `dataHora` está **no futuro** em relação a `agora`, mas **até 30 minutos à frente** (exclusive o passado, inclusive a janela de 30 min).

**Marcos de 10 em 10 minutos:**

- Para cada candidato, calcula-se `minutosRestantes = ChronoUnit.MINUTES.between(agora, dataHora)`.
- Usam-se **janelas de 1 minuto** para não perder o disparo se o relógio do servidor não coincidir com o segundo exato:
  - Marco **30:** `minutosRestantes` entre **29 e 30** (inclusive).
  - Marco **20:** entre **19 e 20**.
  - Marco **10:** entre **9 e 10**.

**Anti-duplicação:**

- Um `ConcurrentHashMap<Long, Set<Integer>>` guarda, por `agendamentoId`, quais marcos (30, 20, 10) já geraram log.
- A cada execução, remove-se do mapa qualquer id que **não** esteja mais na lista de candidatos (agendamento passou da janela ou deixou de ser elegível), evitando crescimento infinito da estrutura.

**Substituir por notificação real:** trocar o corpo de `emitirLembreteSimulado` por chamada a um `NotificationClient` (fila, HTTP, etc.), mantendo a mesma seleção e marcos.

---

### 1.2 Cancelamento automático por atraso

**Regra de negócio:** se o agendamento continua `**PENDENTE`** e o relógio atual está **mais de 30 minutos depois** da `dataHora` marcada, o status passa a `**CANCELADO_POR_ATRASO`**. **Não há exclusão física** da linha; o histórico permanece.

**Implementação:**

- `limite = agora.minusMinutes(30)`.
- Query JPQL de atualização em massa:

```text
UPDATE Agendamento a
SET a.status = 'CANCELADO_POR_ATRASO'
WHERE a.status = 'PENDENTE' AND a.dataHora < :limite
```

- Ou seja: qualquer `PENDENTE` cujo horário de início seja **anterior** a “agora menos 30 minutos” é atualizado. Isso equivale a: “passaram-se mais de 30 minutos após o horário marcado”.

**Efeitos no restante do sistema:**

- Conflitos de horário (`verificarConflito`) **ignoram** agendamentos com status `**CANCELADO`** ou `**CANCELADO_POR_ATRASO`**, para não bloquear novos agendamentos no mesmo slot.
- Conclusão manual e cancelamento manual tratam `**CANCELADO_POR_ATRASO**` como cancelado, onde aplicável.

---

## 2. Índices e performance

- A entidade `**Agendamento**` declara índices JPA em `**data_hora**` e `**status**` (`@Index`), alinhados às consultas do robô (filtro por `PENDENTE` + faixa de `data_hora` / atualização por `status` e `data_hora`).
- Listagens REST usam `**Pageable**` e DTO de projeção (`AgendamentoResumoDTO`) para reduzir memória e tráfego; detalhes no código e no `README.md`.

---

## 3. Testes

O `AgendamentoTaskService` está anotado com `**@Profile("!test")**` e o `ApiApplicationTests` usa `**@ActiveProfiles("test")**`, de forma que o bean do agendador **não** é registrado na suíte de testes — evitando `UPDATE` reais no banco ao subir o contexto.

Para validar manualmente em ambiente local, suba a aplicação **sem** essa flag, crie um agendamento `PENDENTE` no passo com horário dentro da janela ou já atrasado, e observe os logs e o campo `status` no PostgreSQL.