package br.com.f2a.concessionaria.view;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Exibe a identificação do sistema ao iniciar o programa.
     */
    public void exibirCabecalho() {
        System.out.println("============================================");
        System.out.println(" F2A - Controle de Vendas de Veículos");
        System.out.println("============================================");
    }

    /**
     * Exibe uma mensagem informativa ou de erro para o usuário.
     */
    public void exibirMensagem(String mensagem) {
        System.out.println(mensagem);
    }

    /**
     * Mostra uma pergunta e devolve o texto digitado pelo usuário.
     */
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine();
    }

    /**
     * Repete a leitura até que o usuário informe um número inteiro válido.
     */
    public int lerInteiro(String mensagem) {
        while (true) {
            String valorDigitado = lerTexto(mensagem);

            try {
                return Integer.parseInt(valorDigitado.trim());
            } catch (NumberFormatException erro) {
                exibirMensagem("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    /**
     * Lê um valor monetário e aceita tanto ponto quanto vírgula como separador decimal.
     */
    public BigDecimal lerDecimal(String mensagem) {
        while (true) {
            String valorDigitado = lerTexto(mensagem).trim().replace(',', '.');

            try {
                return new BigDecimal(valorDigitado);
            } catch (NumberFormatException erro) {
                exibirMensagem("Valor inválido. Exemplo de preço válido: 45000,00");
            }
        }
    }

    /**
     * Pergunta se um novo cadastro deve ser iniciado e aceita apenas S ou N.
     */
    public boolean confirmarNovoCadastro() {
        while (true) {
            String resposta = lerTexto("Deseja cadastrar outro veículo? (S/N): ").trim();

            if (resposta.equalsIgnoreCase("S")) {
                return true;
            }

            if (resposta.equalsIgnoreCase("N")) {
                return false;
            }

            exibirMensagem("Opção inválida. Digite S para sim ou N para não.");
        }
    }
}
