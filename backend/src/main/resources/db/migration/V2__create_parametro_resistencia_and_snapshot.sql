CREATE TABLE parametro_resistencia (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    descricao VARCHAR(500),
    formato_corpo_prova VARCHAR(20) NOT NULL,
    diametro NUMERIC(12,4) NOT NULL,
    unidade_diametro VARCHAR(10) NOT NULL,
    altura NUMERIC(12,4) NOT NULL,
    unidade_altura VARCHAR(10) NOT NULL,
    diametro_mm NUMERIC(16,6) NOT NULL,
    area_mm2 NUMERIC(18,6) NOT NULL,
    fator_divisor NUMERIC(18,8) NOT NULL,
    unidade_forca VARCHAR(10) NOT NULL,
    unidade_resultado VARCHAR(10) NOT NULL,
    casas_decimais INTEGER NOT NULL,
    regra_arredondamento VARCHAR(20) NOT NULL,
    data_inicio_vigencia DATE NOT NULL,
    data_fim_vigencia DATE,
    padrao BOOLEAN NOT NULL,
    ativo BOOLEAN NOT NULL,
    versao_configuracao INTEGER NOT NULL,
    created_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ,
    version BIGINT
);
CREATE INDEX ix_param_res_ativo ON parametro_resistencia(ativo);
CREATE INDEX ix_param_res_padrao ON parametro_resistencia(padrao);
CREATE INDEX ix_param_res_inicio ON parametro_resistencia(data_inicio_vigencia);
CREATE INDEX ix_param_res_fim ON parametro_resistencia(data_fim_vigencia);
INSERT INTO parametro_resistencia (nome, descricao, formato_corpo_prova, diametro, unidade_diametro, altura, unidade_altura, diametro_mm, area_mm2, fator_divisor, unidade_forca, unidade_resultado, casas_decimais, regra_arredondamento, data_inicio_vigencia, padrao, ativo, versao_configuracao, created_at, updated_at)
VALUES ('Corpo de prova padrão 10 × 20 cm', 'Configuração inicial do sistema', 'CILINDRICO', 10, 'CM', 20, 'CM', 100, 7853.981634, 7.85398163, 'KN', 'MPA', 2, 'HALF_UP', CURRENT_DATE, TRUE, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
ALTER TABLE corpo_de_prova ADD COLUMN parametro_resistencia_id BIGINT REFERENCES parametro_resistencia(id);
ALTER TABLE corpo_de_prova ADD COLUMN parametro_versao INTEGER;
ALTER TABLE corpo_de_prova ADD COLUMN parametro_diametro_mm NUMERIC(16,6);
ALTER TABLE corpo_de_prova ADD COLUMN parametro_area_mm2 NUMERIC(18,6);
ALTER TABLE corpo_de_prova ADD COLUMN parametro_fator_divisor NUMERIC(18,8);
ALTER TABLE corpo_de_prova ADD COLUMN parametro_casas_decimais INTEGER;
ALTER TABLE corpo_de_prova ADD COLUMN parametro_regra_arredondamento VARCHAR(20);
