-- Todo usuário começa como USER; o primeiro ADMIN é definido manualmente
ALTER TABLE usuarios ADD COLUMN papel VARCHAR(20) NOT NULL DEFAULT 'USER';
ALTER TABLE usuarios ADD CONSTRAINT usuarios_papel_check CHECK (papel IN ('USER', 'ADMIN'));
