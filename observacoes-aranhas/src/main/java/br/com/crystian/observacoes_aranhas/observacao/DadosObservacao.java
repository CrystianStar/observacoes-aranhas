package br.com.crystian.observacoes_aranhas.observacao;

import java.time.LocalDate;

public record DadosObservacao(
        String nomeCientifico,
        String municipio,
        LocalDate dataObservacao,
        Integer quantidade
) {}