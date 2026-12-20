CREATE TABLE usuarios (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email              VARCHAR(254) NOT NULL,
    senha_hash         VARCHAR(255),
    nome               VARCHAR(120) NOT NULL,
    email_verificado   BOOLEAN      NOT NULL DEFAULT FALSE,
    status             VARCHAR(20)  NOT NULL DEFAULT 'PENDENTE'
                       CHECK (status IN ('PENDENTE', 'ATIVO', 'BLOQUEADO', 'EXCLUIDO')),
    tentativas_falhas  INT          NOT NULL DEFAULT 0,
    bloqueado_ate      TIMESTAMPTZ,
    ultimo_login_em    TIMESTAMPTZ,
    criado_em          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    atualizado_em      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    versao             BIGINT       NOT NULL DEFAULT 0
);

-- E-mail único ignorando maiúsculas/minúsculas
CREATE UNIQUE INDEX uk_usuarios_email ON usuarios (LOWER(email));
