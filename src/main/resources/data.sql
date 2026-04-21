CREATE DATABASE IF NOT EXISTS prato_na_tela;
USE prato_na_tela;

DROP TABLE IF EXISTS receita_ingredientes;
DROP TABLE IF EXISTS receitas;
DROP TABLE IF EXISTS ingredientes;
DROP TABLE IF EXISTS tipos;
DROP TABLE IF EXISTS gostos;
DROP TABLE IF EXISTS config;

CREATE TABLE gostos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    especificacoes TEXT,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE tipos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE ingredientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    gosto_id INT,
    desconto DECIMAL(5,2) DEFAULT 0,
    descricao TEXT,
    preco_medio DECIMAL(10,2) DEFAULT 0,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (gosto_id) REFERENCES gostos(id)
);

CREATE TABLE receitas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    tipo_id INT,
    gosto_id INT,
    descricao TEXT,
    preco_medio DECIMAL(10,2) DEFAULT 0,
    nota DECIMAL(3,1),
    ativo BOOLEAN DEFAULT TRUE,
    selecionada BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (tipo_id) REFERENCES tipos(id),
    FOREIGN KEY (gosto_id) REFERENCES gostos(id)
);

CREATE TABLE receita_ingredientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    receita_id INT,
    ingrediente_id INT,
    quantidade VARCHAR(50),
    observacoes TEXT,
    FOREIGN KEY (receita_id) REFERENCES receitas(id) ON DELETE CASCADE,
    FOREIGN KEY (ingrediente_id) REFERENCES ingredientes(id)
);

CREATE TABLE config (
    id INT PRIMARY KEY,
    saldo DECIMAL(10,2) DEFAULT 0
);

INSERT INTO gostos (nome, especificacoes, nota) VALUES 
('Doce', 'Sabores doces', 4.5),
('Salgado', 'Sabores salgados', 4.0),
('Azedo', 'Sabores cítricos', 3.5)
ON DUPLICATE KEY UPDATE nome=nome;

INSERT INTO tipos (nome, descricao, nota) VALUES 
('Sobremesa', 'Pratos doces', 4.8),
('Prato Principal', 'Refeição principal', 4.5),
('Entrada', 'Antes do principal', 4.2)
ON DUPLICATE KEY UPDATE nome=nome;

INSERT INTO ingredientes (nome, gosto_id, desconto, descricao, preco_medio, nota) VALUES 
('Açúcar', (SELECT id FROM gostos WHERE nome='Doce'), 0, 'Açúcar refinado', 5.99, 4.5),
('Sal', (SELECT id FROM gostos WHERE nome='Salgado'), 0, 'Sal refinado', 2.50, 4.0),
('Limão', (SELECT id FROM gostos WHERE nome='Azedo'), 0, 'Limão tahiti', 3.99, 4.2)
ON DUPLICATE KEY UPDATE nome=nome;

INSERT INTO receitas (nome, tipo_id, gosto_id, descricao, preco_medio, nota) VALUES 
('Pudim de Leite', (SELECT id FROM tipos WHERE nome='Sobremesa'), (SELECT id FROM gostos WHERE nome='Doce'), 'Pudim com calda de caramelo', 25.90, 5.0),
('Feijoada', (SELECT id FROM tipos WHERE nome='Prato Principal'), (SELECT id FROM gostos WHERE nome='Salgado'), 'Feijoada completa', 45.90, 4.8)
ON DUPLICATE KEY UPDATE nome=nome;

INSERT INTO receita_ingredientes (receita_id, ingrediente_id, quantidade, observacoes) VALUES 
((SELECT id FROM receitas WHERE nome='Pudim de Leite'), (SELECT id FROM ingredientes WHERE nome='Açúcar'), '1 lata', 'Leite condensado'),
((SELECT id FROM receitas WHERE nome='Feijoada'), (SELECT id FROM ingredientes WHERE nome='Sal'), '2 colheres', 'Sal a gosto')
ON DUPLICATE KEY UPDATE quantidade=quantidade;

INSERT INTO config (id, saldo) VALUES (1, 0) ON DUPLICATE KEY UPDATE saldo=saldo;

SELECT 'Banco prato_na_tela criado e populado com sucesso!' AS Status;