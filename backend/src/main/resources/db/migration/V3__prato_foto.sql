-- Foto do prato enviada pelo painel (upload), guardada no banco para
-- sobreviver a redeploys (disco do Render e efemero).
CREATE TABLE prato_foto (
    prato_id BIGINT PRIMARY KEY REFERENCES prato(id) ON DELETE CASCADE,
    content_type VARCHAR(50) NOT NULL,
    dados BYTEA NOT NULL,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
