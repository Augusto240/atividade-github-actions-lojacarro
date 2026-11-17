DROP DATABASE IF EXISTS josecarro;
CREATE DATABASE josecarro DEFAULT CHARSET utf8mb4;
USE josecarro;

CREATE TABLE usuario (
  id bigint NOT NULL AUTO_INCREMENT,
  nome varchar(100) NOT NULL,
  email varchar(150) NOT NULL,
  senha varchar(100) NOT NULL,
  telefone varchar(20) DEFAULT NULL,
  perfil enum('ADMINISTRADOR','CLIENTE') NOT NULL,
  criado_em datetime(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuario_email (email)
);

CREATE TABLE veiculo (
  id bigint NOT NULL AUTO_INCREMENT,
  marca varchar(60) NOT NULL,
  modelo varchar(80) NOT NULL,
  ano_fabricacao int NOT NULL,
  ano_modelo int NOT NULL,
  cor varchar(40) NOT NULL,
  quilometragem int NOT NULL,
  combustivel enum('DIESEL','ELETRICO','ETANOL','FLEX','GASOLINA','HIBRIDO') NOT NULL,
  transmissao enum('AUTOMATICA','MANUAL') NOT NULL,
  preco decimal(12,2) NOT NULL,
  descricao varchar(1000) DEFAULT NULL,
  situacao enum('DISPONIVEL','INATIVO','VENDIDO') NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE foto_veiculo (
  id bigint NOT NULL AUTO_INCREMENT,
  veiculo_id bigint NOT NULL,
  arquivo varchar(60) NOT NULL,
  tipo varchar(20) NOT NULL,
  tamanho bigint NOT NULL,
  principal bit(1) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_foto_arquivo (arquivo),
  CONSTRAINT fk_foto_veiculo FOREIGN KEY (veiculo_id) REFERENCES veiculo (id)
);

CREATE TABLE agendamento (
  id bigint NOT NULL AUTO_INCREMENT,
  cliente_id bigint NOT NULL,
  veiculo_id bigint NOT NULL,
  inicio datetime(6) NOT NULL,
  fim datetime(6) NOT NULL,
  situacao enum('CANCELADO','CONFIRMADO','REALIZADO') NOT NULL,
  criado_em datetime(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_agendamento_veiculo_inicio (veiculo_id, inicio),
  CONSTRAINT fk_agendamento_cliente FOREIGN KEY (cliente_id) REFERENCES usuario (id),
  CONSTRAINT fk_agendamento_veiculo FOREIGN KEY (veiculo_id) REFERENCES veiculo (id)
);

CREATE TABLE venda (
  id bigint NOT NULL AUTO_INCREMENT,
  veiculo_id bigint NOT NULL,
  cliente varchar(100) NOT NULL,
  valor decimal(12,2) NOT NULL,
  data_venda date NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_venda_veiculo FOREIGN KEY (veiculo_id) REFERENCES veiculo (id)
);

CREATE TABLE lancamento (
  id bigint NOT NULL AUTO_INCREMENT,
  descricao varchar(150) NOT NULL,
  tipo enum('DESPESA','RECEITA') NOT NULL,
  valor decimal(12,2) NOT NULL,
  data date NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE auditoria (
  id bigint NOT NULL AUTO_INCREMENT,
  acao varchar(40) NOT NULL,
  responsavel varchar(150) NOT NULL,
  detalhes varchar(1000) NOT NULL,
  data_hora datetime(6) NOT NULL,
  hash_anterior varchar(64) NOT NULL,
  hash varchar(64) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_auditoria_hash (hash)
);

INSERT INTO usuario (nome, email, senha, telefone, perfil, criado_em) VALUES
  ('Administrador', 'admin@lojacarro.com', '$2a$10$EqS6aCLGuH6s/m.aIuadYOCAphhkL0.DQa2VRHVh9D/SShXw5OsCy', NULL, 'ADMINISTRADOR', NOW()),
  ('Maria Oliveira', 'maria@email.com', '$2a$10$UsHJDA/d4Fh9WJUr9EGtsuI3lYirWodk0dm5MkedR3faLhBaLSZEu', '84999990001', 'CLIENTE', NOW()),
  ('Joao Pedro', 'joao@email.com', '$2a$10$UsHJDA/d4Fh9WJUr9EGtsuI3lYirWodk0dm5MkedR3faLhBaLSZEu', '84999990002', 'CLIENTE', NOW());

INSERT INTO lancamento (descricao, tipo, valor, data) VALUES
  ('Aluguel da loja', 'DESPESA', 3500.00, CURDATE()),
  ('Comissao de venda', 'RECEITA', 4200.00, CURDATE());
