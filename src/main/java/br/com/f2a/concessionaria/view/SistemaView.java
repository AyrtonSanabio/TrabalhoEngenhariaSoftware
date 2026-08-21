package br.com.f2a.concessionaria.view;

import java.util.Scanner;

public class SistemaView {

    private final Scanner scanner;

    public SistemaView(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Exibe as opções disponíveis no menu principal.
     */
    public void exibirMenuPrincipal() {
        System.out.println("""

                === CONCESSIONÁRIA ===
                1 - Cadastrar veículo
                2 - Listar veículos
                3 - Buscar veículo
                4 - Cadastrar cliente
                5 - Listar clientes
                6 - Buscar cliente por CPF
                7 - Cadastrar vendedor
                8 - Listar vendedores
                9 - Buscar vendedor por código  
                10 - Registrar venda
                11 - Listar vendas
                0 - Sair
                """);
    }

    /**
     * Lê e devolve a opção escolhida pelo usuário.
     */
    public int lerOpcao() {
        System.out.print("Escolha uma opção: ");
        return scanner.nextInt();
    }

    public void exibirMensagem(String msg){
        System.out.printf("\n%s", msg);
    }
}
