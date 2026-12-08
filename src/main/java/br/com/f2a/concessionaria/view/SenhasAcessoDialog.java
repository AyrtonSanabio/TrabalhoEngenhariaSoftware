package br.com.f2a.concessionaria.view;

import java.awt.Component;
import java.awt.GridLayout;
import java.util.Arrays;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import br.com.f2a.concessionaria.controller.AcessoController;
import br.com.f2a.concessionaria.model.CredencialVendedor;
import br.com.f2a.concessionaria.model.Perfil;

/** Dialogo do menu do administrador para trocar a senha de entrada de um perfil. */
final class SenhasAcessoDialog {

    private SenhasAcessoDialog() {
    }

    static void abrir(Component pai, AcessoController acessos) {
        JComboBox<Perfil> perfil = new JComboBox<>(Perfil.values());
        perfil.setRenderer((lista, valor, indice, selecionado, foco) -> new JLabel(
                valor == null ? "" : valor.getDescricao() + " (" + valor.getUsuario() + ")"));
        JPasswordField nova = new JPasswordField(16);
        JPasswordField confirmacao = new JPasswordField(16);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Acesso:")); formulario.add(perfil);
        formulario.add(new JLabel("Nova senha:")); formulario.add(nova);
        formulario.add(new JLabel("Confirmar senha:")); formulario.add(confirmacao);
        formulario.add(new JLabel("Regras:"));
        formulario.add(new JLabel("<html>Mínimo de " + CredencialVendedor.TAMANHO_MINIMO
                + " caracteres e diferente<br>da senha do outro acesso.</html>"));

        char[] digitada = null;
        char[] repetida = null;
        try {
            if (JOptionPane.showConfirmDialog(pai, formulario, "Senhas de acesso",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            digitada = nova.getPassword();
            repetida = confirmacao.getPassword();
            Perfil escolhido = (Perfil) perfil.getSelectedItem();
            acessos.trocarSenha(escolhido, digitada, repetida);
            JOptionPane.showMessageDialog(pai, "Senha de " + escolhido.getDescricao().toLowerCase()
                    + " alterada.");
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(pai, erro.getMessage(), "Não foi possível trocar a senha",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            if (digitada != null) Arrays.fill(digitada, '\0');
            if (repetida != null) Arrays.fill(repetida, '\0');
            nova.setText("");
            confirmacao.setText("");
        }
    }
}
