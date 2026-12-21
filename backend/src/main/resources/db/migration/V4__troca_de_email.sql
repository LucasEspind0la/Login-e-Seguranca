-- E-mail novo aguardando confirmação (o login continua com o e-mail atual até confirmar)
ALTER TABLE usuarios ADD COLUMN email_pendente VARCHAR(254);

-- Novo tipo de token: TROCAR_EMAIL
ALTER TABLE tokens_verificacao DROP CONSTRAINT tokens_verificacao_tipo_check;
ALTER TABLE tokens_verificacao ADD CONSTRAINT tokens_verificacao_tipo_check
    CHECK (tipo IN ('VERIFICACAO_EMAIL', 'REDEFINIR_SENHA', 'MAGIC_LINK', 'TROCAR_EMAIL'));
