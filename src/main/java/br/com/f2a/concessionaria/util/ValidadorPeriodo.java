package br.com.f2a.concessionaria.util;

import java.time.LocalDate;

public final class ValidadorPeriodo {

    private ValidadorPeriodo() {
    }

    /**
     * Valida o intervalo informado pelo usuario.
     *
     * Nao devolve nada: ou passa direto, ou lanca IllegalArgumentException com
     * a mensagem pronta. E o mesmo contrato dos controllers do projeto, entao
     * a tela so precisa capturar e exibir.
     *
     * @param inicio primeiro dia do periodo
     * @param fim    ultimo dia do periodo
     */
    public static void validar(LocalDate inicio, LocalDate fim) {
        if (inicio == null) {
            throw new IllegalArgumentException("Informe a data inicial.");
        }

        if (fim == null) {
            throw new IllegalArgumentException("Informe a data final.");
        }

        // isAfter compara so a data, sem hora. Datas iguais sao aceitas: um
        // periodo de um dia so e valido.
        if (inicio.isAfter(fim)) {
            throw new IllegalArgumentException("A data inicial não pode ser maior que a final.");
        }

        // Nao existe venda no futuro, entao um periodo que termina depois de
        // hoje so pode ser erro de digitacao.
        if (fim.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("O período não pode terminar no futuro.");
        }
    }

    /**
     * Versao que devolve true ou false em vez de lancar erro.
     *
     * Serve para habilitar ou desabilitar um botao na tela sem precisar de
     * try/catch a cada tecla digitada.
     */
    public static boolean ehValido(LocalDate inicio, LocalDate fim) {
        try {
            validar(inicio, fim);
            return true;
        } catch (IllegalArgumentException erro) {
            return false;
        }
    }
}
