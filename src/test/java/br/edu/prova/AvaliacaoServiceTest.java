package br.edu.prova;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {
    @Mock AvaliacaoRepository repository;
    @Mock ApplicationEventPublisher eventos;
    @InjectMocks AvaliacaoService service;

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void criaAvaliacaoNegativa(int nota) {
        simularCadastro();

        var avaliacao = service.criar(new NovaAvaliacao(" Ana ", " Demorou ", nota));

        assertThat(avaliacao.autor).isEqualTo("Ana");
        assertThat(avaliacao.conteudo).isEqualTo("Demorou");
        var ordem = inOrder(eventos);
        ordem.verify(eventos).publishEvent(new AvaliacaoAlterada(
            avaliacao.id, AvaliacaoAlterada.Operacao.CREATE, avaliacao.dataAvaliacao));
        ordem.verify(eventos).publishEvent(new AvaliacaoNegativa(avaliacao.id, nota));
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5})
    void criaAvaliacaoSemModeracao(int nota) {
        simularCadastro();

        var avaliacao = service.criar(new NovaAvaliacao("Ana", "Bom", nota));

        verify(eventos).publishEvent(new AvaliacaoAlterada(
            avaliacao.id, AvaliacaoAlterada.Operacao.CREATE, avaliacao.dataAvaliacao));
        verifyNoMoreInteractions(eventos);
    }

    @Test
    void listaPorDataMaisRecente() {
        var ordem = Sort.by(Sort.Direction.DESC, "dataAvaliacao").and(Sort.by("id"));
        var esperado = List.of(new Avaliacao());
        when(repository.findAll(ordem)).thenReturn(esperado);

        assertThat(service.listar()).isEqualTo(esperado);
    }

    @Test
    void buscaPorId() {
        var id = UUID.randomUUID();
        var avaliacao = new Avaliacao();
        when(repository.findById(id)).thenReturn(Optional.of(avaliacao));

        assertThat(service.buscar(id)).isSameAs(avaliacao);
    }

    @Test
    void buscaInexistenteRetorna404() {
        var id = UUID.randomUUID();

        assertThatThrownBy(() -> service.buscar(id))
            .isInstanceOfSatisfying(ResponseStatusException.class, erro ->
                assertThat(erro.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void excluiEAudita() {
        var id = UUID.randomUUID();
        var avaliacao = new Avaliacao();
        when(repository.findById(id)).thenReturn(Optional.of(avaliacao));

        service.excluir(id);

        var evento = ArgumentCaptor.forClass(AvaliacaoAlterada.class);
        var ordem = inOrder(repository, eventos);
        ordem.verify(repository).delete(avaliacao);
        ordem.verify(repository).flush();
        ordem.verify(eventos).publishEvent(evento.capture());
        assertThat(evento.getValue().avaliacaoId()).isEqualTo(id);
        assertThat(evento.getValue().operacao()).isEqualTo(AvaliacaoAlterada.Operacao.DELETE);
        assertThat(evento.getValue().timestamp()).isNotNull();
    }

    @Test
    void exclusaoInexistenteNaoGeraEvento() {
        var id = UUID.randomUUID();

        assertThatThrownBy(() -> service.excluir(id))
            .isInstanceOfSatisfying(ResponseStatusException.class, erro ->
                assertThat(erro.getStatusCode().value()).isEqualTo(404));

        verifyNoInteractions(eventos);
        verify(repository).findById(id);
        verifyNoMoreInteractions(repository);
    }

    private void simularCadastro() {
        when(repository.saveAndFlush(any(Avaliacao.class))).thenAnswer(invocacao -> {
            Avaliacao avaliacao = invocacao.getArgument(0);
            avaliacao.id = UUID.randomUUID();
            return avaliacao;
        });
    }
}
