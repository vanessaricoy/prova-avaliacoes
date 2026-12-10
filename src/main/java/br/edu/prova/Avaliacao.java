package br.edu.prova;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "avaliacoes")
public class Avaliacao {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID id;

    @Column(nullable = false, length = 150)
    public String autor;

    @Column(nullable = false, length = 4000)
    public String conteudo;

    @Column(nullable = false)
    public int nota;

    @Column(nullable = false)
    public Instant dataAvaliacao;

    protected Avaliacao() {}

    public Avaliacao(NovaAvaliacao dto, Instant dataAvaliacao) {
        this.autor = dto.autor().trim();
        this.conteudo = dto.conteudo().trim();
        this.nota = dto.nota();
        this.dataAvaliacao = dataAvaliacao;
    }
}
