package br.com.f2a.concessionaria.model;

public record RelatorioDefinicao(String codigo, String titulo, String categoria, String explicacao,
                                 boolean pedeMesAno) {
    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
