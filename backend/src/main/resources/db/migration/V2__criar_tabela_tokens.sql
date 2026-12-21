CREATE TABLE tokens_verificacao (
    id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id  UUID        NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    tipo        VARCHAR(30) NOT NULL
                CHECK (tipo IN ('VERIFICACAO_EMAIL', 'REDEFINIR_SENHA', 'MAGIC_LINK')),
    token_hash  CHAR(64)    NOT NULL,           -- SHA-256 em hexadecimal, nunca o token puro
    expira_em   TIMESTAMPTZ NOT NULL,
    usado_em    TIMESTAMPTZ,                    -- preenchido no uso: cada token vale uma vez só
    criado_em   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_tokens_hash    ON tokens_verificacao (token_hash);
CREATE INDEX        idx_tokens_usuario ON tokens_verificacao (usuario_id, tipo);
