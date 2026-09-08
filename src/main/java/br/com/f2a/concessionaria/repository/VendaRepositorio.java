package br.com.f2a.concessionaria.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.f2a.concessionaria.model.Venda;

/**
 * Repositorio em memoria para o historico de vendas.
 */
public class VendaRepositorio {

    private final List<Venda> vendas = new ArrayList<>();

    /**
     * Salva uma venda no final do historico.
     */
    public void salvar(Venda venda) {
        if (venda == null) {
            throw new IllegalArgumentException("Venda não informada.");
        }

        vendas.add(venda);
    }

    /**
     * Retorna as vendas na ordem em que foram registradas.
     */
    public List<Venda> listarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(vendas));
    }
}