CREATE EXTENSION IF NOT EXISTS vector;

ALTER TABLE documents
    ADD COLUMN IF NOT EXISTS embedding vector(768);

-- Índice HNSW para búsqueda por similitud coseno
CREATE INDEX IF NOT EXISTS idx_documents_embedding_hnsw
    ON documents USING HNSW (embedding vector_cosine_ops);