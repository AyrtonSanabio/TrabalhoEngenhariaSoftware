package br.com.f2a.concessionaria.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.util.NormalizadorTexto;

/**
 * Guarda e consulta os vendedores enquanto nao existe banco de dados.
 * Segue o mesmo formato do ClienteRepository. A unica coisa que esta classe
 * faz e armazenar e devolver dados regra de negocio fica no controller.
 */
public class VendedorRepository {

    /*
     * Map      → estrutura de chave e valor
     * String   → tipo da chave: código do vendedor
     * Vendedor → tipo do valor: objeto Vendedor
     *
     * LinkedHashMap (e nao HashMap) guarda a ordem de cadastro, entao a
     * listagem sai na ordem em que os vendedores foram inseridos.
     */
    private final Map<String, Vendedor> vendedoresPorCodigo = new LinkedHashMap<>();

    // O que fazer depois de cada salvar(). Por padrao nada; o Main liga a
    // gravacao em .txt aqui.
    private Runnable aoSalvar = () -> { };

    public void aoSalvar(Runnable acao) {
        this.aoSalvar = acao;
    }

    //padroniza o texto
    private String chave(String codigo) {
        return NormalizadorTexto.normalizar(codigo);
    }

    /**
     * Critério de aceite: impedir dois vendedores com o mesmo código.
     * containsKey retorna true se a chave já existir no mapa.
     */
    public boolean existePorCodigo(String codigo) {
        if (codigo == null) {
            return false;
        }

        return vendedoresPorCodigo.containsKey(chave(codigo));
    }

    /**
     * criterio de aceite: salvar vendedores por codigo.
     * recusa codigo repetido.
     */
    public void salvar(Vendedor vendedor) {
        if (vendedor == null) {
            throw new IllegalArgumentException("Vendedor não informado!");
        }

        String codigo = chave(vendedor.getCodigo());

        if (existePorCodigo(codigo)) {
            throw new IllegalArgumentException("Código já cadastrado.");
        }

        vendedoresPorCodigo.put(codigo, vendedor);
        aoSalvar.run();
    }

    public Vendedor buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }

        return vendedoresPorCodigo.get(chave(codigo));
    }

    
    public List<Vendedor> listarTodos() {
        return new ArrayList<>(vendedoresPorCodigo.values());
    }
}
