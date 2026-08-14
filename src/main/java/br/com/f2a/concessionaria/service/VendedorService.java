package br.com.f2a.concessionaria.service;

import br.com.f2a.concessionaria.model.Vendedor;
import br.com.f2a.concessionaria.repository.VendedorRepository;

import java.util.Collections;
import java.util.List;

public class VendedorService {

    private final VendedorRepository repository;

    public VendedorService(VendedorRepository repository) {
        this.repository = repository;
    }

    /**
     * Cadastra um vendedor e impede códigos duplicados.
     */
    public Vendedor cadastrar(String codigo, String nome) {
        Vendedor vendedor = new Vendedor(codigo, nome);

        if (repository.existePorCodigo(vendedor.getCodigo())) {
            throw new IllegalArgumentException(
                    "Já existe um vendedor com o código " + vendedor.getCodigo() + ".");
        }

        repository.salvar(vendedor);
        return vendedor;
    }

    public List<Vendedor> listarTodos() {
        return repository.listarTodos();
    }

    public List<Vendedor> buscarPorCodigo(String codigo) {
        String codigoNormalizado = Vendedor.normalizarCodigo(codigo);
        Vendedor vendedor = repository.buscarPorCodigo(codigoNormalizado);

        if (vendedor == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(vendedor);
    }

    /**
     * Obtém um vendedor para operações que exigem que ele exista.
     */
    public Vendedor obterPorCodigo(String codigo) {
        String codigoNormalizado = Vendedor.normalizarCodigo(codigo);
        Vendedor vendedor = repository.buscarPorCodigo(codigoNormalizado);

        if (vendedor == null) {
            throw new IllegalArgumentException(
                    "Nenhum vendedor encontrado com o código " + codigoNormalizado + ".");
        }

        return vendedor;
    }
}
