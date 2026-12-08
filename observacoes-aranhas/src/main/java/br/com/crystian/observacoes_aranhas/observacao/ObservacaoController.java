package br.com.crystian.observacoes_aranhas.observacao;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/observacoes")
public class ObservacaoController {

    private final ObservacaoService service;

    public ObservacaoController(ObservacaoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Observacao cadastrar(@RequestBody DadosObservacao dados) {
        return service.cadastrar(dados);
    }

    @GetMapping
    public List<Observacao> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Observacao buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PutMapping("/{id}")
    public Observacao atualizar(@PathVariable Long id,
                                @RequestBody DadosObservacao dados) {
        return service.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> entradaInvalida(IllegalArgumentException erro) {
        return Map.of("erro", erro.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> observacaoNaoEncontrada(NoSuchElementException erro) {
        return Map.of("erro", erro.getMessage());
    }
}