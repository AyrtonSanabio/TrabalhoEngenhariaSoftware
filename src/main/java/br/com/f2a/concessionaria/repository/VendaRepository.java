package br.com.f2a.concessionaria.repository;

import br.com.f2a.concessionaria.model.Venda;

import java.util.ArrayList;
import java.util.List;

public class VendaRepository {

    private final List<Venda> vendas = new ArrayList<>();

    public void salvar(Venda venda) {
        vendas.add(venda);
    }

    public List<Venda> listarTodas() {
        return new ArrayList<>(vendas);
    }
}
