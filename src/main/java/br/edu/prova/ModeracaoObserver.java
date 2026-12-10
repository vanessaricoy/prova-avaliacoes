package br.edu.prova;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ModeracaoObserver {
    private static final Logger LOG = LoggerFactory.getLogger(ModeracaoObserver.class);

    // Log só depois do commit.
    @TransactionalEventListener
    public void avisar(AvaliacaoNegativa evento) {
        LOG.warn("Uma avaliação negativa foi feita. ID={} nota={}", evento.avaliacaoId(), evento.nota());
    }
}
