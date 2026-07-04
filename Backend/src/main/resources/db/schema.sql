-- ============================================================
-- Civitas DB Schema
-- ============================================================

CREATE TABLE IF NOT EXISTS ocorrencias (
    id                  BIGSERIAL PRIMARY KEY,
    descricao           TEXT                NOT NULL,
    tipo                VARCHAR(30)         NOT NULL,
    latitude            DOUBLE PRECISION,
    longitude           DOUBLE PRECISION,
    imagem_url          VARCHAR(500),
    imagem_dados        BYTEA,
    imagem_content_type VARCHAR(100),
    data_criacao        TIMESTAMP           NOT NULL DEFAULT NOW(),
    data_atualizacao    TIMESTAMP,
    status              VARCHAR(20)         NOT NULL DEFAULT 'ABERTO',
    telefone_usuario    VARCHAR(30)         NOT NULL,
    endereco_aproximado VARCHAR(300)
);

CREATE INDEX IF NOT EXISTS idx_ocorrencias_status ON ocorrencias(status);
CREATE INDEX IF NOT EXISTS idx_ocorrencias_tipo ON ocorrencias(tipo);
CREATE INDEX IF NOT EXISTS idx_ocorrencias_data_criacao ON ocorrencias(data_criacao);
CREATE INDEX IF NOT EXISTS idx_ocorrencias_telefone ON ocorrencias(telefone_usuario);

CREATE TABLE IF NOT EXISTS ocorrencia_status_historico (
    id                  BIGSERIAL PRIMARY KEY,
    ocorrencia_id       BIGINT              NOT NULL,
    status_anterior     VARCHAR(20),
    status_novo         VARCHAR(20)         NOT NULL,
    responsavel_nome    VARCHAR(120)        NOT NULL,
    prova_texto         VARCHAR(3000)       NOT NULL,
    prova_imagem_url    VARCHAR(500),
    data_alteracao      TIMESTAMP           NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_ocorrencia_status_historico_ocorrencia
        FOREIGN KEY (ocorrencia_id) REFERENCES ocorrencias(id)
);

CREATE INDEX IF NOT EXISTS idx_hist_ocorrencia_id ON ocorrencia_status_historico(ocorrencia_id);
CREATE INDEX IF NOT EXISTS idx_hist_data_alteracao ON ocorrencia_status_historico(data_alteracao);
