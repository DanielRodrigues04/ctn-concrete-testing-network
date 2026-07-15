CREATE TABLE historico_diario (
    id BIGSERIAL PRIMARY KEY,
    diario_id BIGINT NOT NULL REFERENCES diario_ambiental(id),
    acao VARCHAR(20) NOT NULL,
    versao BIGINT NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX ix_historico_diario_id ON historico_diario(diario_id);
