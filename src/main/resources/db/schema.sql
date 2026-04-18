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
