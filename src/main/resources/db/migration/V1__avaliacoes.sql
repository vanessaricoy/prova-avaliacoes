CREATE TABLE avaliacoes (
    id UUID PRIMARY KEY,
    autor VARCHAR(150) NOT NULL,
    conteudo VARCHAR(4000) NOT NULL,
    nota INTEGER NOT NULL CHECK (nota BETWEEN 1 AND 5),
    data_avaliacao TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE auditoria_avaliacoes (
    id UUID PRIMARY KEY,
    avaliacao_id UUID NOT NULL,
    operacao VARCHAR(10) NOT NULL CHECK (operacao IN ('CREATE', 'DELETE')),
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_auditoria_avaliacao ON auditoria_avaliacoes (avaliacao_id);
