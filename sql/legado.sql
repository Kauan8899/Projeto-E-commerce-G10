-- Exclusivo para banco da versão original. Faça backup e leia o README.
USE g10_entrega2;
SELECT email, COUNT(*) FROM cliente GROUP BY email HAVING COUNT(*) > 1;
-- Resolva duplicidades antes de continuar. Se email já é UNIQUE, pule a linha seguinte.
ALTER TABLE cliente ADD UNIQUE INDEX uq_cliente_email(email);
ALTER TABLE cliente MODIFY senha VARCHAR(255) NULL, ADD COLUMN senha_hash VARCHAR(255) NULL;
ALTER TABLE produto ENGINE=InnoDB, MODIFY preco DECIMAL(10,2) NOT NULL;
