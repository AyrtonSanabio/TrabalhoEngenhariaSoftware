package br.com.f2a.concessionaria.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public record RelatorioResultado(RelatorioDefinicao definicao, List<String> colunas,
                                 List<List<Object>> linhas) {
    public RelatorioResultado {
        colunas = List.copyOf(colunas);
        linhas = linhas.stream()
                .map(linha -> Collections.unmodifiableList(new ArrayList<>(linha)))
                .toList();
    }
}
