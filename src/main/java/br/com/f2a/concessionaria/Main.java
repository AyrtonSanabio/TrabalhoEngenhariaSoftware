package br.com.f2a.concessionaria;

import java.nio.file.Path;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.repository.ClienteRepository;
import br.com.f2a.concessionaria.repository.ExportadorTxt;
import br.com.f2a.concessionaria.repository.ImportadorTxt;
import br.com.f2a.concessionaria.repository.VeiculoRepository;
import br.com.f2a.concessionaria.repository.VendaRepositorio;
import br.com.f2a.concessionaria.repository.VendedorRepository;
import br.com.f2a.concessionaria.view.MenuPrincipalView;

public class Main {

    public static void main(String[] args) {
        aplicarAparenciaDoSistema();

        // Criado UMA vez e repassado adiante: e ele que guarda a lista de
        // veiculos. 
        VeiculoRepository veiculoRepository = new VeiculoRepository();
        VeiculoController veiculoController = new VeiculoController(veiculoRepository);
        ClienteRepository clienteRepository = new ClienteRepository();
        ClienteController clienteController = new ClienteController(clienteRepository);
        VendedorRepository vendedorRepository = new VendedorRepository();
        VendedorController vendedorController = new VendedorController(vendedorRepository);
        VendaRepositorio vendaRepositorio = new VendaRepositorio();
        VendaController vendaController = new VendaController(veiculoController, clienteController,
            vendedorController, vendaRepositorio);

        // Salvamento basico em .txt na pasta "dados", dentro da pasta onde o
        // programa roda. Primeiro carrega o que ja foi gravado; so depois liga
        // a gravacao, para o carregamento nao reescrever os arquivos.
        Path pastaDados = Path.of("dados");
        new ImportadorTxt(pastaDados, veiculoRepository, clienteRepository,
            vendedorRepository, vendaRepositorio).carregarTudo();
        new ExportadorTxt(pastaDados, veiculoRepository, clienteRepository,
            vendedorRepository, vendaRepositorio).ativar();

        // invokeLater joga a criacao da janela para a thread grafica do Swing.
        // Essa e a forma recomendada em Java: todo componente visual deve ser
        // criado e alterado nessa thread, nunca direto na main.
        SwingUtilities.invokeLater(
                () -> new MenuPrincipalView(veiculoController, clienteController, vendedorController,
                    vendaController).setVisible(true));
    }

    /**
     * Faz o Swing usar a aparencia nativa do sistema operacional.
     * Sem isto, a janela fica com o tema antigo do proprio Java, que parece
     * software dos anos 90. Com isto, no Windows os botoes e campos ficam com
     * o visual do Windows.
     */
    private static void aplicarAparenciaDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Nao foi possivel aplicar o tema do sistema: " + e.getMessage());
        }
    }
}
