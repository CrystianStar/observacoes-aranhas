package br.com.crystian.observacoes_aranhas.observacao;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ObservacaoControllerTest {

    @Test
    void responde404QuandoIdNaoExiste() throws Exception {
        ObservacaoService service = mock(ObservacaoService.class);
        when(service.buscar(99L))
                .thenThrow(new NoSuchElementException("Observação não encontrada: 99"));

        MockMvc mvc = MockMvcBuilders
                .standaloneSetup(new ObservacaoController(service))
                .build();

        mvc.perform(get("/api/observacoes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Observação não encontrada: 99"));
    }
}