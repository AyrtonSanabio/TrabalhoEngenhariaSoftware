package br.com.f2a.concessionaria.view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

import br.com.f2a.concessionaria.controller.ClienteController;
import br.com.f2a.concessionaria.controller.RelatorioController;
import br.com.f2a.concessionaria.controller.VeiculoController;
import br.com.f2a.concessionaria.controller.VendaController;
import br.com.f2a.concessionaria.controller.VendedorController;
import br.com.f2a.concessionaria.repository.jdbc.ConexaoBanco;
import br.com.f2a.concessionaria.repository.jdbc.JdbcClienteRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVeiculoRepository;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendaRepositorio;
import br.com.f2a.concessionaria.repository.jdbc.JdbcVendedorRepository;
import br.com.f2a.concessionaria.repository.jdbc.RelatorioRepository;

/** Utilitário manual: renderiza duas telas para inspeção, sem alterar o banco. */
public class CapturaVisualAplicacao {

    public static void main(String[] args) throws Exception {
        Path bancoArquivo = Path.of(args[0]);
        Path pasta = Path.of(args[1]);
        Files.createDirectories(pasta);

        SwingUtilities.invokeAndWait(() -> {
            try {
                ConexaoBanco banco = new ConexaoBanco(bancoArquivo);
                var veiculos = new VeiculoController(new JdbcVeiculoRepository(banco));
                var clientes = new ClienteController(new JdbcClienteRepository(banco));
                var vendedores = new VendedorController(new JdbcVendedorRepository(banco));
                var vendas = new VendaController(veiculos, clientes, vendedores,
                        new JdbcVendaRepositorio(banco));
                var relatorios = new RelatorioController(new RelatorioRepository(banco));
                MenuPrincipalView janela = new MenuPrincipalView(
                        veiculos, clientes, vendedores, vendas, relatorios);
                janela.setSize(1360, 900);
                janela.setVisible(true);
                salvar(janela, pasta.resolve("tela_inicial.png"));
                botao(janela, "Relatórios SQL").doClick();
                botao(janela, "Executar consulta").doClick();
                salvar(janela, pasta.resolve("tela_relatorios.png"));
                janela.dispose();
            } catch (Exception erro) {
                throw new RuntimeException(erro);
            }
        });
    }

    private static JButton botao(Container raiz, String texto) {
        for (Component componente : raiz.getComponents()) {
            if (componente instanceof JButton botao && texto.equals(botao.getText())) return botao;
            if (componente instanceof Container filho) {
                try {
                    return botao(filho, texto);
                } catch (IllegalArgumentException ignorado) {
                    // continua procurando
                }
            }
        }
        throw new IllegalArgumentException("Botão não encontrado: " + texto);
    }

    private static void salvar(MenuPrincipalView janela, Path arquivo) throws Exception {
        janela.validate();
        BufferedImage imagem = new BufferedImage(janela.getWidth(), janela.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D desenho = imagem.createGraphics();
        janela.paint(desenho);
        desenho.dispose();
        ImageIO.write(imagem, "png", arquivo.toFile());
        System.out.println("Captura: " + arquivo.toAbsolutePath());
    }
}
