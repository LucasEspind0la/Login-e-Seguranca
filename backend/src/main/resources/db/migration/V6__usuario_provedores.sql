-- Qual conta do Google/GitHub pertence a qual usuário do Portão
CREATE TABLE usuario_provedores (
    id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id      UUID          NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    provedor        VARCHAR(20)   NOT NULL,   -- google, github
    id_no_provedor  VARCHAR(255)  NOT NULL,   -- o ID da pessoa no provedor (nunca muda, ao contrário do e-mail)
    email           VARCHAR(254),
    criado_em       TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX uk_provedor_id      ON usuario_provedores (provedor, id_no_provedor);
CREATE UNIQUE INDEX uk_usuario_provedor ON usuario_provedores (usuario_id, provedor);
