CREATE TABLE funcionario (
    id UUID PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cargo VARCHAR(30) NOT NULL,
    CONSTRAINT ck_funcionario_cargo CHECK (cargo IN ('ADMINISTRADOR', 'GERENTE', 'RECEPCIONISTA'))
);