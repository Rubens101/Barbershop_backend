# Final checklist — exclusões, validação e integridade

## 1. Endpoints `DELETE` e quem pode usar


| Recurso                    | Método | Caminho                   | Quem pode deletar / efeito                                                                                                                                                                                                     |
| -------------------------- | ------ | ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Usuário                    | DELETE | `/api/usuarios/{id}`      | Somente `**ROLE_ADMIN**` (via `SecurityConfig`). Exclusão **física** apenas se **não** houver agendamentos vinculados; caso contrário o serviço retorna **422** (`RegraNegocioException`).                                     |
| Profissional               | DELETE | `/api/profissionais/{id}` | Somente `**ROLE_ADMIN`**. Se existir agendamento vinculado: **soft delete** (`ativo = false`). Senão: exclusão física.                                                                                                         |
| Serviço                    | DELETE | `/api/servico/{id}`       | Somente `**ROLE_ADMIN`**. Idem: soft delete com vínculos; senão exclusão física.                                                                                                                                               |
| Unidade                    | DELETE | `/api/unidade/{id}`       | Somente `**ROLE_ADMIN`**. Idem: soft delete com vínculos; senão exclusão física.                                                                                                                                               |
| Agendamento (cancelamento) | DELETE | `/api/agendamentos/{id}`  | Qualquer usuário **autenticado**; regra de negócio: **cliente** só o próprio agendamento; `**ADMIN`** pode cancelar **qualquer** um. `**BARBEIRO`** não cancela agendamento de terceiros (apenas o próprio, se for o titular). |


> Rotas administrativas com prefixos `/api/usuarios/`**, `/api/servico/**`, `/api/profissionais/**`, `/api/unidade/**` no método **DELETE** exigem `**hasRole('ADMIN')`** no `SecurityConfig`. O cancelamento de agendamento **não** usa essas regras; usa autenticação geral + serviço.

---

## 2. Como rodar as validações

### Validação em tempo de requisição (Bean Validation)

1. Envie JSON com campos obrigatórios conforme entidades/DTOs (`@NotBlank`, `@NotNull`, etc.).
2. Use header `Content-Type: application/json`.
3. Em erro **400**, a API retorna `**ErroValidacaoCamposResponse`**:

```json
{
  "ocorridoEm": "2026-05-05T12:00:00Z",
  "camposInvalidos": [
    { "campo": "nome", "mensagem": "O nome do serviço é obrigatório." }
  ]
}
```

### Testes automatizados

Na raiz do projeto:

```powershell
.\mvnw.cmd test
```

### Script SQL de limpeza (dados inconsistentes)

Arquivo `limpeza_dados.sql` na raiz. Exemplo (PostgreSQL):

```bash
psql -h localhost -U postgres -d flux_db -f limpeza_dados.sql
```

Revise backups antes de rodar em produção.

---

## 3. Camadas de validação


| Camada                          | O quê                                                                                       |
| ------------------------------- | ------------------------------------------------------------------------------------------- |
| Bean Validation (`@Valid`)      | Rejeita corpo inválido antes do serviço (HTTP 400 + lista de campos).                       |
| JPA `@Column(nullable = false)` | Segunda linha de defesa no banco / modelo (campos críticos nas entidades).                  |
| Regras de negócio               | Ex.: exclusão de usuário com agendamentos; cadastro inativo não aceito em novo agendamento. |


---

## 4. Integridade ao “deletar” profissional / serviço / unidade

- Campo `**ativo**` (`Boolean`, default `true`): catálogos listam apenas registros ativos.
- **DELETE** na API: se existirem agendamentos referenciando o registro, o sistema **desativa** (`ativo = false`) em vez de apagar a linha, evitando violação de FK e mantendo histórico.

---

## 5. Sugestões para o README do GitHub (futuro)

- **Docker / Compose**: já há `Dockerfile` e `docker-compose.yml`; documentar variáveis (`SPRING_`*, `API_SECURITY_TOKEN_SECRET`) e fluxo `docker compose up --build`.
- **Notificações**: lembretes por e-mail/WhatsApp antes do horário do agendamento (integração externa + fila).
- **Dashboards**: métricas de ocupação por profissional/unidade (endpoint agregado ou export CSV).
- **Flyway/Liquibase**: substituir `ddl-auto=update` em produção por migrações versionadas.
- **Testes de integração**: `@SpringBootTest` + Testcontainers para CI sem PostgreSQL local.
- **Rate limiting** no login e observabilidade (OpenTelemetry, logs estruturados).

