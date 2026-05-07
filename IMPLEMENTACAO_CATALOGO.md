# Implementação do catálogo (profissionais, serviços, unidades)

Este documento descreve os DTOs de resposta, os novos endpoints de listagem, a matriz de acesso (RBAC) após o ajuste do `SecurityConfig`, e como o front-end pode consumir os dados para montar o fluxo de agendamento.

---

## 1. Novos DTOs (`com.fluxbarbearia.api.dtos`)

Cada DTO expõe apenas dados seguros para o cliente e possui **construtor a partir da entidade** para mapeamento com `stream().map(DTO::new)`.

### `ProfissionalResponseDTO`


| Campo           | Tipo     | Origem na entidade                                                                   |
| --------------- | -------- | ------------------------------------------------------------------------------------ |
| `id`            | `Long`   | `Profissional.id`                                                                    |
| `nome`          | `String` | `Profissional.nome`                                                                  |
| `especialidade` | `String` | `Profissional.especialidade`, ou `Profissional.cargo` se especialidade estiver vazia |
| `fotoUrl`       | `String` | `Profissional.fotoUrl` (pode ser `null`)                                             |


### `ServicoResponseDTO`


| Campo              | Tipo      | Origem na entidade                                             |
| ------------------ | --------- | -------------------------------------------------------------- |
| `id`               | `Long`    | `Servico.id`                                                   |
| `nome`             | `String`  | `Servico.nome`                                                 |
| `preco`            | `Double`  | `Servico.preco`                                                |
| `duracaoEmMinutos` | `Integer` | `Servico.duracaoEmMinutos` (pode ser `null` até preenchimento) |
| `descricao`        | `String`  | `Servico.descricao`                                            |


### `UnidadeResponseDTO`


| Campo      | Tipo     | Origem na entidade                                     |
| ---------- | -------- | ------------------------------------------------------ |
| `id`       | `Long`   | `Unidade.id`                                           |
| `nome`     | `String` | `Unidade.nome`                                         |
| `endereco` | `String` | `Unidade.endereco`                                     |
| `telefone` | `String` | `Unidade.telefone` (pode ser `null` até preenchimento) |


### Evolução do modelo (banco)

Foram adicionados campos nas entidades para alinhar com os DTOs (Hibernate `ddl-auto=update` cria as colunas em desenvolvimento):

- **Profissional**: `especialidade`, `fotoUrl` (o campo `cargo` permanece por compatibilidade).
- **Servico**: `duracaoEmMinutos`.
- **Unidade**: `telefone`.

---

## 2. Novos endpoints de listagem (GET)

Todos exigem **usuário autenticado** (JWT) conforme `SecurityConfig`.


| Método  | Caminho              | Resposta                        |
| ------- | -------------------- | ------------------------------- |
| **GET** | `/api/profissionais` | `List<ProfissionalResponseDTO>` |
| **GET** | `/api/servico`       | `List<ServicoResponseDTO>`      |
| **GET** | `/api/unidade`       | `List<UnidadeResponseDTO>`      |


Os endpoints de cadastro existentes permanecem:


| Método | Caminho                       | Corpo          | Quem pode                             |
| ------ | ----------------------------- | -------------- | ------------------------------------- |
| POST   | `/api/profissionais/cadastro` | `Profissional` | `ADMIN`, `BARBEIRO` (`@PreAuthorize`) |
| POST   | `/api/servico/cadastro`       | `Servico`      | `ADMIN`, `BARBEIRO`                   |
| POST   | `/api/unidade/cadastro`       | `Unidade`      | `ADMIN`, `BARBEIRO`                   |


---

## 3. RBAC — quem acessa o quê (atualizado)

Papéis no token: `ROLE_CLIENTE`, `ROLE_BARBEIRO`, `ROLE_ADMIN` (derivados de `PerfilUsuario`).

### Regras explícitas no `SecurityConfig`


| Recurso                        | Método | Caminho (padrão)                                        | Permissão                                    |
| ------------------------------ | ------ | ------------------------------------------------------- | -------------------------------------------- |
| Documentação OpenAPI / Swagger | GET    | `/v3/api-docs/`**, `/swagger-ui/`**, `/swagger-ui.html` | Público                                      |
| Login                          | POST   | `/api/auth/login`                                       | Público                                      |
| Registro de cliente            | POST   | `/api/usuarios/registrar`                               | Público                                      |
| Lista geral de agendamentos    | GET    | `/api/agendamentos`                                     | `**ADMIN`, `BARBEIRO**`                      |
| Concluir agendamento           | POST   | `/api/agendamentos/*/concluir`                          | `**ADMIN`, `BARBEIRO**`                      |
| Catálogo — profissionais       | GET    | `/api/profissionais`                                    | **Autenticado** (qualquer papel)             |
| Catálogo — serviços            | GET    | `/api/servico`                                          | **Autenticado**                              |
| Catálogo — unidades            | GET    | `/api/unidade`                                          | **Autenticado**                              |
| Criar agendamento              | POST   | `/api/agendamentos`                                     | **Autenticado** (cliente logado é o titular) |


### Demais rotas (resumo)


| Recurso                                   | Observação                                                                                                      |
| ----------------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| `GET /api/usuarios`                       | `ADMIN` (`@PreAuthorize` no controller)                                                                         |
| `GET /api/agendamentos/meus-agendamentos` | Autenticado (histórico do usuário do token)                                                                     |
| `DELETE /api/agendamentos/{id}`           | Autenticado; regras de negócio no serviço (cliente só o próprio; `ADMIN`/`BARBEIRO` podem cancelar qualquer um) |
| POST de cadastro em catálogo              | `ADMIN` ou `BARBEIRO` (`@PreAuthorize`)                                                                         |


### Erro de permissão (403)

`AccessDeniedException` é tratada pelo `GlobalExceptionHandler` com JSON `**ErroPadraoResponse`**: `mensagem` e `ocorridoEm` (`Instant`).

---

## 4. Front-end: consumo das listas no fluxo de agendamento

1. **Autenticação**
  - `POST /api/auth/login` com `email` e `senha`.  
  - Guardar o JWT e enviar `Authorization: Bearer <token>` em todas as chamadas abaixo.
2. **Carregar catálogo (em paralelo ou em sequência)**
  - `GET /api/unidade` → popular seletor de unidade (`id`, `nome`, `endereco`, `telefone`).  
  - `GET /api/servico` → lista de serviços (`id`, `nome`, `preco`, `duracaoEmMinutos`, `descricao`) para escolha e exibição de preço/duração.  
  - `GET /api/profissionais` → lista de profissionais (`id`, `nome`, `especialidade`, `fotoUrl`) para escolha e avatar.
3. **Montar o corpo do agendamento**
  - `POST /api/agendamentos` com JSON:
   O usuário titular é sempre o **usuário logado**; não enviar `usuarioId` no corpo.
4. **Pós-agendamento (cliente)**
  - `GET /api/agendamentos/meus-agendamentos` para listar histórico.  
  - `DELETE /api/agendamentos/{id}` para cancelar, quando permitido pela regra de negócio.
5. **Painel staff (`ADMIN` / `BARBEIRO`)**
  - `GET /api/agendamentos` para visão geral.  
  - `POST /api/agendamentos/{id}/concluir` para concluir e creditar fidelidade.

---

## 5. Melhorias de código aplicadas nesta entrega

- `**@Transactional`** nos métodos de escrita dos serviços de catálogo: `salvarProfissional`, `salvarServico`, `salvarUnidade`.  
- `**listarTodos`** nos mesmos serviços com `**@Transactional(readOnly = true)`**.  
- `**@EnableMethodSecurity**` já estava ativo em `SecurityConfig` para suportar `@PreAuthorize` nos cadastros.  
- `**GlobalExceptionHandler**`: resposta JSON amigável para `**AccessDeniedException**` (403), com mensagem detalhada quando disponível.