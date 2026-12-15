
-- 1. Adiciona a coluna de senha
ALTER TABLE usuarios
    ADD COLUMN senha VARCHAR(100);

-- 2. Atualiza os quatro usuários existentes com a senha provisória
UPDATE usuarios
SET senha = '$2a$10$zfZ3p8tzLirsN4cNgd21Zeelbr0vs5Rua3MSSLKkf2Ni1DEXmcXRq';

-- 3. Torna a senha obrigatória
ALTER TABLE usuarios
    ALTER COLUMN senha SET NOT NULL;

-- 4. Remove a restrição antiga de tipos de usuário
ALTER TABLE usuarios
DROP CONSTRAINT ck_usuario_tipo;

-- 5. Permite os três perfis exigidos pelo projeto
ALTER TABLE usuarios
    ADD CONSTRAINT ck_usuario_tipo
        CHECK (tipo IN ('ADMIN', 'SOLICITANTE', 'TECNICO'));

-- 6. Cria o administrador inicial
INSERT INTO usuarios (nome, email, matricula, tipo, setor_id, senha)
VALUES (
           'Administrador Sistema',
           'admin@ifrn.edu.br',
           '2026000',
           'ADMIN',
           NULL,
           '$2a$10$zfZ3p8tzLirsN4cNgd21Zeelbr0vs5Rua3MSSLKkf2Ni1DEXmcXRq'
       );
