-- Execute conectado a g10_entrega2, após conferir SELECT DATABASE().
-- Migração aditiva para as tabelas cliente e produto da entrega anterior.
CREATE TABLE IF NOT EXISTS pedido (
    numero CHAR(36) PRIMARY KEY,
    checkout_id CHAR(36) NOT NULL UNIQUE,
    cliente_id INT NOT NULL,
    emissao TIMESTAMP(6) NOT NULL,
    subtotal DECIMAL(30,2) NOT NULL,
    embalagem VARCHAR(30) NOT NULL,
    taxa_embalagem DECIMAL(10,2) NOT NULL,
    descricao_entrega VARCHAR(180) NOT NULL,
    valor_entrega DECIMAL(10,2) NOT NULL,
    total DECIMAL(30,2) NOT NULL,
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedido_item (
    pedido_numero CHAR(36) NOT NULL,
    linha INT NOT NULL,
    produto_id INT NULL,
    nome_produto VARCHAR(120) NOT NULL,
    quantidade INT NOT NULL CHECK (quantidade > 0),
    preco_unitario DECIMAL(10,2) NOT NULL,
    estoque_apos INT NOT NULL CHECK (estoque_apos >= 0),
    PRIMARY KEY (pedido_numero, linha),
    FOREIGN KEY (pedido_numero) REFERENCES pedido(numero),
    FOREIGN KEY (produto_id) REFERENCES produto(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagamento (
    pedido_numero CHAR(36) PRIMARY KEY,
    forma VARCHAR(30) NOT NULL,
    valor DECIMAL(30,2) NOT NULL,
    FOREIGN KEY (pedido_numero) REFERENCES pedido(numero)
) ENGINE=InnoDB;
