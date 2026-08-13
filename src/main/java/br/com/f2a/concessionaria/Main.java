package br.com.f2a.concessionaria;

import br.com.f2a.concessionaria.controller.SistemaController;
import br.com.f2a.concessionaria.view.ConsoleView;

public class Main {

    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        SistemaController controller = new SistemaController(view);

        controller.iniciar();
    }
}
