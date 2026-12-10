package br.edu.prova;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class AvaliacaoControllerIT {
    @Autowired MockMvc mvc;
    @Autowired AvaliacaoRepository avaliacoes;
    @Autowired RegistroAuditoriaRepository auditoria;

    @Test
    void postCriaAvaliacaoEAvisaModeracao(CapturedOutput saida) throws Exception {
        var resposta = mvc.perform(post("/avaliacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"autor":"Ana","conteudo":"Atendimento demorou","nota":2}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.autor").value("Ana"))
            .andExpect(jsonPath("$.conteudo").value("Atendimento demorou"))
            .andExpect(jsonPath("$.nota").value(2))
            .andExpect(jsonPath("$.dataAvaliacao").isNotEmpty())
            .andReturn().getResponse();

        var caminho = resposta.getHeader("Location");
        var id = UUID.fromString(caminho.substring("/avaliacoes/".length()));
        assertThat(avaliacoes.findById(id)).isPresent();
        assertThat(saida.getAll()).contains("Uma avaliação negativa foi feita. ID=" + id + " nota=2");

        mvc.perform(get(caminho)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));
        mvc.perform(get("/avaliacoes")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(delete(caminho)).andExpect(status().isNoContent());
        mvc.perform(get(caminho)).andExpect(status().isNotFound());

        var registros = auditoria.findByAvaliacaoIdOrderByTimestampAsc(id);
        assertThat(registros).extracting(registro -> registro.operacao)
            .containsExactly(AvaliacaoAlterada.Operacao.CREATE, AvaliacaoAlterada.Operacao.DELETE);
        assertThat(registros).allSatisfy(registro -> assertThat(registro.timestamp).isNotNull());
    }

    @Test
    void postRejeitaNotaForaDaFaixa() throws Exception {
        mvc.perform(post("/avaliacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"autor":"Ana","conteudo":"Atendimento","nota":6}
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fields.nota").exists());
    }
}
