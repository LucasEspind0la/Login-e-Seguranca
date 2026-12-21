CREATE TABLE refresh_tokens (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id   UUID         NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    familia_id   UUID         NOT NULL,   -- todos os tokens de um mesmo login (uma "sessão")
    token_hash   CHAR(64)     NOT NULL,
    expira_em    TIMESTAMPTZ  NOT NULL,
    usado_em     TIMESTAMPTZ,             -- preenchido quando é trocado por um novo
    revogado_em  TIMESTAMPTZ,             -- logout ou suspeita de roubo
    ip           VARCHAR(45),
    user_agent   VARCHAR(255),
    criado_em    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_refresh_hash     ON refresh_tokens (token_hash);
CREATE INDEX        idx_refresh_familia ON refresh_tokens (familia_id);
CREATE INDEX        idx_refresh_usuario ON refresh_tokens (usuario_id);
