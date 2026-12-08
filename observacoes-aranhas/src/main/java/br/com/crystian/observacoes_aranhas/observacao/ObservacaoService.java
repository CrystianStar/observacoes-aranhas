package br.com.crystian.observacoes_aranhas.observacao;

import java.util.List;
import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ObservacaoService {

    private static final Logger log = LoggerFactory.getLogger(ObservacaoService.class);
    private final ObservacaoRepository repository;

    public ObservacaoService(ObservacaoRepository repository) {
        this.repository = repository;
    }

    public List<Observacao> listar() {
        return repository.findAll();
    }

    public Observacao buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Observação não encontrada: " + id));
    }

    @Transactional
    public Observacao cadastrar(DadosObservacao dados) {
        validar(dados);

        Observacao nova = new Observacao(
                dados.nomeCientifico(),
                dados.municipio(),
                dados.dataObservacao(),
                dados.quantidade()
        );

        Observacao salva = repository.save(nova);
        log.info("Cadastro de observação processado, id={}", salva.getId());
        return salva;
    }

    @Transactional
    public Observacao atualizar(Long id, DadosObservacao dados) {
        Observacao existente = buscar(id);
        validar(dados);
        existente.atualizar(dados);
        return repository.save(existente);
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscar(id));
    }

    private void validar(DadosObservacao dados) {
        if (dados.quantidade() == null || dados.quantidade() < 1) {
            throw new IllegalArgumentException(
                    "Informe pelo menos um indivíduo observado.");
        }

        if (dados.nomeCientifico() == null || dados.nomeCientifico().isBlank()
                || dados.municipio() == null || dados.municipio().isBlank()
                || dados.dataObservacao() == null) {
            throw new IllegalArgumentException(
                    "Informe nome científico, município e data.");
        }
    }
}