package br.com.crystian.observacoes_aranhas.observacao;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObservacaoServiceTest {

    @Mock
    private ObservacaoRepository repository;

    @InjectMocks
    private ObservacaoService service;

    private DadosObservacao dados(int quantidade) {
        return new DadosObservacao(
                "Argiope argentata", "Maceió",
                LocalDate.of(2026, 12, 8), quantidade
        );
    }

    @Test
    void cadastraObservacaoValida() {
        // Arrange: prepara a entrada e simula a resposta do repositório.
        DadosObservacao entrada = dados(2);
        when(repository.save(any(Observacao.class)))
                .thenAnswer(chamada -> chamada.getArgument(0));

        // Act: executa o cadastro pelo serviço real.
        Observacao resultado = service.cadastrar(entrada);

        // Assert: confere os dados e verifica se o serviço pediu a gravação.
        assertEquals(2, resultado.getQuantidade());
        assertEquals("Maceió", resultado.getMunicipio());
        verify(repository).save(resultado);
    }

    @Test
    void buscaObservacaoExistente() {
        Observacao existente = new Observacao(
                "Argiope argentata", "Maceió",
                LocalDate.of(2026, 12, 8), 1
        );
        when(repository.findById(7L)).thenReturn(Optional.of(existente));

        assertSame(existente, service.buscar(7L));
        verify(repository).findById(7L);
    }

    @Test
    void rejeitaQuantidadeZeroSemGravar() {
        assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(dados(0)));

        verify(repository, never()).save(any());
    }

    @Test
    void informaQuandoIdNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.buscar(99L));
    }
}