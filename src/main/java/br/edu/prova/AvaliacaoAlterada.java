package br.edu.prova;

import java.time.Instant;
import java.util.UUID;

public record AvaliacaoAlterada(UUID avaliacaoId, Operacao operacao, Instant timestamp) {
    public enum Operacao { CREATE, DELETE }
}
