package br.com.f2a.concessionaria.controller;

import br.com.f2a.concessionaria.view.ConsoleView;

public class SistemaController {

    private final ConsoleView view;

    public SistemaController(ConsoleView view) {
        this.view = view;
    }

    public void iniciar() {
        view.exibirCabecalho();
        view.exibirMensagem("Estrutura inicial criada. O próximo passo é implementar o cadastro de veículos.");
    }
}
