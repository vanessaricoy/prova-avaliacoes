package br.edu.prova;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auditoria_avaliacoes")
public class RegistroAuditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @Column(nullable = false)
    public UUID avaliacaoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    public AvaliacaoAlterada.Operacao operacao;

    @Column(nullable = false)
    public Instant timestamp;

    protected RegistroAuditoria() {}

    public RegistroAuditoria(AvaliacaoAlterada evento) {
        avaliacaoId = evento.avaliacaoId();
        operacao = evento.operacao();
        timestamp = evento.timestamp();
    }
}
