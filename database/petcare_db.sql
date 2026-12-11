DROP DATABASE IF EXISTS petcare_db;

CREATE DATABASE petcare_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE petcare_db;

-- 1. Tabela de Usuários (Login e controle de perfil)
CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    perfil VARCHAR(30) NOT NULL
);

-- 2. Tabela de Clientes (Tutores - RF01)
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cpf VARCHAR(20) NOT NULL UNIQUE,
    telefone VARCHAR(25),
    email VARCHAR(120)
);

-- 3. Tabela de Pets (RF02 / RN01 - vínculo obrigatório com cliente)
CREATE TABLE pets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    especie VARCHAR(40) NOT NULL,
    raca VARCHAR(80),
    peso DOUBLE NOT NULL,
    cliente_id INT NOT NULL,
    CONSTRAINT fk_pet_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id) ON DELETE RESTRICT
);

-- 4. Tabela de Serviços (RF03)
CREATE TABLE servicos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    valor_base DOUBLE NOT NULL
);

-- 5. Tabela de Agendamentos (RF04 / RF05 / RN03 / RN04)
CREATE TABLE agendamentos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    data_hora VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Agendado',
    valor_final DOUBLE NOT NULL,
    pet_id INT NOT NULL,
    servico_id INT NOT NULL,
    CONSTRAINT fk_agendamento_pet FOREIGN KEY (pet_id)
        REFERENCES pets(id) ON DELETE RESTRICT,
    CONSTRAINT fk_agendamento_servico FOREIGN KEY (servico_id)
        REFERENCES servicos(id) ON DELETE RESTRICT
);

-- ============================================================
-- POVOAMENTO INICIAL PARA TESTES
-- ============================================================

INSERT INTO usuarios (login, senha, nome, perfil) VALUES
('admin', '123', 'Admin', 'Administrador'),
('atendente', '123', 'Atendente', 'Atendente');

INSERT INTO clientes (nome, cpf, telefone, email) VALUES
('Lucas Alves', '123.456.789-00', '(34) 99891-7215', 'lucas@email.com'),
('Ana Carolina Souza', '234.567.890-11', '(34) 99123-4567', 'ana.souza@email.com'),
('Carlos Eduardo Lima', '345.678.901-22', '(34) 99234-5678', 'carlos.lima@email.com'),
('Marina Dias', '456.789.012-33', '(34) 99345-6789', 'marina.dias@email.com');

INSERT INTO pets (nome, especie, raca, peso, cliente_id) VALUES
('Bento', 'Cachorro', 'Pinscher', 3.0, 1),
('Thor', 'Cachorro', 'Golden Retriever', 31.5, 2),
('Luna', 'Cachorro', 'Beagle', 14.2, 3),
('Mel', 'Gato', 'Siamês', 4.1, 4);

INSERT INTO servicos (nome, descricao, valor_base) VALUES
('Banho Completo', 'Banho com shampoo neutro, secagem e escovação', 50.00),
('Tosa Higiênica', 'Tosa em regiões sensíveis, corte de unhas e limpeza', 40.00),
('Combo Banho + Tosa', 'Banho completo associado à tosa geral na máquina/tesoura', 80.00),
('Hidratação de Pelos', 'Aplicação de máscara hidratante e finalização', 35.00);

INSERT INTO agendamentos (data_hora, status, valor_final, pet_id, servico_id) VALUES
('15/12/2026 14:00', 'Agendado', 80.00, 1, 3),
('15/12/2026 15:30', 'Concluído', 70.00, 2, 1),
('16/12/2026 09:00', 'Agendado', 48.00, 3, 2),
('16/12/2026 11:00', 'Cancelado', 50.00, 4, 1);

-- Conferência rápida
SELECT 'usuarios' AS tabela, COUNT(*) AS total FROM usuarios
UNION ALL SELECT 'clientes', COUNT(*) FROM clientes
UNION ALL SELECT 'pets', COUNT(*) FROM pets
UNION ALL SELECT 'servicos', COUNT(*) FROM servicos
UNION ALL SELECT 'agendamentos', COUNT(*) FROM agendamentos;
