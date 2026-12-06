PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS usuario (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    nome          TEXT    NOT NULL,
    nome_usuario  TEXT    NOT NULL UNIQUE,
    senha_hash    TEXT    NOT NULL,
    perfil        TEXT    NOT NULL CHECK (perfil IN ('ADMIN', 'OPERADOR')),
    ativo         INTEGER NOT NULL DEFAULT 1,
    criado_em     TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS produto (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_barras   TEXT    NOT NULL UNIQUE,
    nome            TEXT    NOT NULL,
    categoria       TEXT    NOT NULL,
    unidade         TEXT    NOT NULL CHECK (unidade IN ('UN', 'KG')),
    custo           NUMERIC NOT NULL DEFAULT 0 CHECK (custo >= 0),
    preco           NUMERIC NOT NULL DEFAULT 0 CHECK (preco >= 0),
    saldo           NUMERIC NOT NULL DEFAULT 0 CHECK (saldo >= 0),
    estoque_minimo  NUMERIC NOT NULL DEFAULT 0 CHECK (estoque_minimo >= 0),
    validade        TEXT,
    ativo           INTEGER NOT NULL DEFAULT 1,
    criado_em       TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS movimento (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    produto_id  INTEGER NOT NULL REFERENCES produto (id),
    tipo        TEXT    NOT NULL CHECK (tipo IN ('ENTRADA', 'SAIDA', 'AJUSTE')),
    quantidade  NUMERIC NOT NULL CHECK (quantidade > 0),
    saldo_apos  NUMERIC NOT NULL CHECK (saldo_apos >= 0),
    origem      TEXT    NOT NULL,
    usuario_id  INTEGER NOT NULL REFERENCES usuario (id),
    observacao  TEXT,
    criado_em   TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS ix_movimento_produto_data ON movimento (produto_id, criado_em);
CREATE INDEX IF NOT EXISTS ix_movimento_data ON movimento (criado_em);

CREATE TABLE IF NOT EXISTS alerta (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    produto_id    INTEGER NOT NULL REFERENCES produto (id),
    tipo          TEXT    NOT NULL CHECK (tipo IN ('RUPTURA', 'RISCO', 'VALIDADE')),
    status        TEXT    NOT NULL DEFAULT 'ABERTO' CHECK (status IN ('ABERTO', 'RESOLVIDO')),
    gerado_em     TEXT    NOT NULL,
    resolvido_em  TEXT,
    resolvido_por INTEGER REFERENCES usuario (id)
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_alerta_aberto
    ON alerta (produto_id, tipo)
    WHERE status = 'ABERTO';

CREATE INDEX IF NOT EXISTS ix_alerta_status ON alerta (status, tipo);

CREATE TABLE IF NOT EXISTS parametro (
    chave         TEXT PRIMARY KEY,
    valor         TEXT NOT NULL,
    descricao     TEXT,
    atualizado_em TEXT,
    atualizado_por INTEGER REFERENCES usuario (id)
);
