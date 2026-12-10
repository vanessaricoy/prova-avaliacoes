package br.edu.prova;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaObserver {
    private final RegistroAuditoriaRepository repository;

    public AuditoriaObserver(RegistroAuditoriaRepository repository) {
        this.repository = repository;
    }

    // Grava junto com a operação.
    @EventListener
    public void registrar(AvaliacaoAlterada evento) {
        repository.save(new RegistroAuditoria(evento));
    }
}
