package br.com.f2a.concessionaria.view;

public class ConsoleView {

    public void exibirCabecalho() {
        System.out.println("============================================");
        System.out.println(" F2A - Controle de Vendas de Veículos");
        System.out.println("============================================");
    }

    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }
}
