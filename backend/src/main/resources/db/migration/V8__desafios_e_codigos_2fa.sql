-- Desafio: ponte entre "senha certa" e "codigo certo" (5 minutos, uso unico)
CREATE TABLE desafios_2fa (
    id          UUID PRIMARY KEY,
    usuario_id  UUID        NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    token_hash  CHAR(64)    NOT NULL UNIQUE,
    expira_em   TIMESTAMPTZ NOT NULL,
    usado_em    TIMESTAMPTZ,
    criado_em   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_desafios_2fa_usuario ON desafios_2fa (usuario_id);

-- Codigos de recuperacao: guardados so como hash, cada um vale uma vez
CREATE TABLE codigos_recuperacao (
    id          UUID PRIMARY KEY,
    usuario_id  UUID        NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    codigo_hash CHAR(64)    NOT NULL,
    usado_em    TIMESTAMPTZ,
    criado_em   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_codigos_recuperacao_usuario ON codigos_recuperacao (usuario_id);
