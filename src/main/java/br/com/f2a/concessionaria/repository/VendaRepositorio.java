package br.com.f2a.concessionaria.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import br.com.f2a.concessionaria.model.Venda;

/**
 * Repositorio em memoria para o historico de vendas.
 */
public class VendaRepositorio {

    private final List<Venda> vendas = new ArrayList<>();

    // O que fazer depois de cada salvar(). Por padrao nada; o Main liga a
    // gravacao em .txt aqui.
    private Runnable aoSalvar = () -> { };

    public void aoSalvar(Runnable acao) {
        this.aoSalvar = acao;
    }

    /**
     * Salva uma venda no final do historico.
     */
    public void salvar(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda não informada.");
        }

        vendas.add(venda);
        aoSalvar.run();
    }

    /** Retorna uma cópia imutável ordenada da venda mais recente para a mais antiga. */
    public List<Venda> listarTodos() {
        List<Venda> historico = new ArrayList<>(vendas);
        historico.sort(Comparator.comparing(Venda::getData).reversed());
        return List.copyOf(historico);
    }
}
