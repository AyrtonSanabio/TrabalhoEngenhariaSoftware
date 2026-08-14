package br.com.f2a.concessionaria.repository;

import br.com.f2a.concessionaria.model.Vendedor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VendedorRepository {

    private final Map<String, Vendedor> vendedoresPorCodigo = new LinkedHashMap<>();

    public void salvar(Vendedor vendedor) {
        vendedoresPorCodigo.put(vendedor.getCodigo(), vendedor);
    }

    public boolean existePorCodigo(String codigo) {
        return vendedoresPorCodigo.containsKey(codigo);
    }

    public Vendedor buscarPorCodigo(String codigo) {
        return vendedoresPorCodigo.get(codigo);
    }

    public List<Vendedor> listarTodos() {
        return new ArrayList<>(vendedoresPorCodigo.values());
    }
}
