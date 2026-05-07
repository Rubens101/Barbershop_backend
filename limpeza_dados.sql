-- Script de limpeza / consistência (PostgreSQL) — executar com backup ou em ambiente de dev.
-- Ajuste nomes de schema se necessário (padrão: public).

BEGIN;

-- 1) Agendamentos com chaves ausentes (dados impossíveis de exibir de forma consistente)
DELETE FROM agendamentos
WHERE usuario_id IS NULL
   OR servico_id IS NULL
   OR profissional_id IS NULL
   OR unidade_id IS NULL;

-- 2) Usuários sem identificação mínima
DELETE FROM users
WHERE email IS NULL
   OR btrim(email) = ''
   OR nome IS NULL
   OR btrim(nome) = '';

-- 3) Pontos de fidelidade nulos
UPDATE users
SET pontos_fidelidade = 0
WHERE pontos_fidelidade IS NULL;

-- 4) Pós-migração: novos campos obrigatórios (ajuste valores default conforme seu negócio)
UPDATE servicos SET duracao_em_minutos = 30 WHERE duracao_em_minutos IS NULL;
UPDATE servicos SET ativo = TRUE WHERE ativo IS NULL;
UPDATE profissionais SET ativo = TRUE WHERE ativo IS NULL;
UPDATE profissionais SET cargo = 'Profissional' WHERE cargo IS NULL OR btrim(cargo) = '';
UPDATE unidades SET ativo = TRUE WHERE ativo IS NULL;
UPDATE agendamentos SET status = 'PENDENTE' WHERE status IS NULL OR btrim(status) = '';

COMMIT;
