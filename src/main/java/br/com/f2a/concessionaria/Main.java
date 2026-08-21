package br.com.f2a.concessionaria;

import java.util.Scanner;

import br.com.f2a.concessionaria.controller.SistemaController;
import br.com.f2a.concessionaria.view.SistemaView;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SistemaView sistemaView = new SistemaView(scanner);
        SistemaController sistemaController = new SistemaController(sistemaView);

        int opcao = -1;

        while (opcao != 0) {
            sistemaView.exibirMenuPrincipal();
            opcao = sistemaView.lerOpcao();
            sistemaController.executarOpcaoPrincipal(opcao);
        }

        scanner.close();
    }
}
