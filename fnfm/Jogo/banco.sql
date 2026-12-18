-- Tabelas do jogo. Rode conectado ao banco "jogo" (no pgAdmin: Query Tool do banco jogo).
CREATE TABLE IF NOT EXISTS jogadores(
    nome VARCHAR(30) PRIMARY KEY,
    pontos INT DEFAULT 0,
    maior_noite INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS upgrades(
    nome VARCHAR(30) REFERENCES jogadores,
    tipo INT,
    nivel INT,
    PRIMARY KEY (nome, tipo)
);

CREATE TABLE IF NOT EXISTS partidas(
    id SERIAL PRIMARY KEY,
    nome VARCHAR(30) REFERENCES jogadores,
    noite INT,
    venceu BOOLEAN,
    data TIMESTAMP DEFAULT now()
);

CREATE TABLE IF NOT EXISTS saves(
    nome VARCHAR(30) PRIMARY KEY REFERENCES jogadores,
    noite INT NOT NULL,
    dinheiro INT NOT NULL,
    escolhas TEXT NOT NULL DEFAULT ''
);
