package br.com.f2a.concessionaria.controller;

import java.util.List;

import br.com.f2a.concessionaria.model.RelatorioDefinicao;
import br.com.f2a.concessionaria.model.RelatorioResultado;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;

public class RelatorioController {

    private final RelatorioRepository repository;

    public RelatorioController(RelatorioRepository repository) {
        this.repository = repository;
    }

    public List<RelatorioDefinicao> listar() {
        return repository.listar();
    }

    public RelatorioResultado executar(RelatorioDefinicao definicao, String mes, String ano) {
        if (definicao == null) {
            throw new IllegalArgumentException("Selecione um relatório.");
        }
        Integer numeroMes = definicao.pedeMesAno() ? lerInteiro(mes, "Mês") : null;
        Integer numeroAno = definicao.pedeMesAno() ? lerInteiro(ano, "Ano") : null;
        return repository.executar(definicao.codigo(), numeroMes, numeroAno);
    }

    private static int lerInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException(campo + " deve conter apenas números.");
        }
    }
}
