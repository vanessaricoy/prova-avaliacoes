package br.edu.prova;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class AvaliacaoService {
    private final AvaliacaoRepository repository;
    private final ApplicationEventPublisher eventos;

    public AvaliacaoService(AvaliacaoRepository repository, ApplicationEventPublisher eventos) {
        this.repository = repository;
        this.eventos = eventos;
    }

    @Transactional
    public Avaliacao criar(NovaAvaliacao dto) {
        var agora = Instant.now();
        var avaliacao = repository.saveAndFlush(new Avaliacao(dto, agora));
        eventos.publishEvent(new AvaliacaoAlterada(avaliacao.id, AvaliacaoAlterada.Operacao.CREATE, agora));
        if (avaliacao.nota <= 2) {
            eventos.publishEvent(new AvaliacaoNegativa(avaliacao.id, avaliacao.nota));
        }
        return avaliacao;
    }

    public List<Avaliacao> listar() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dataAvaliacao").and(Sort.by("id")));
    }

    public Avaliacao buscar(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Avaliação não encontrada"));
    }

    @Transactional
    public void excluir(UUID id) {
        repository.delete(buscar(id));
        repository.flush();
        eventos.publishEvent(new AvaliacaoAlterada(id, AvaliacaoAlterada.Operacao.DELETE, Instant.now()));
    }
}
