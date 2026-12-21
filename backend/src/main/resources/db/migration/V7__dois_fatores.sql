CREATE TABLE dois_fatores (
    usuario_id      UUID PRIMARY KEY REFERENCES usuarios(id) ON DELETE CASCADE,
    segredo_cifrado VARCHAR(255) NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT FALSE,
    ativado_em      TIMESTAMPTZ,
    ultimo_passo    BIGINT       NOT NULL DEFAULT 0,
    criado_em       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
