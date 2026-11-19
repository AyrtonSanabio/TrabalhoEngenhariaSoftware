package br.com.f2a.concessionaria.repository;

/**
 * Diz se o ultimo salvamento chegou aos arquivos .txt.
 *
 * O cadastro sempre fica na memoria, mesmo quando o arquivo nao pode ser
 * gravado (pasta sem permissao, disco cheio, arquivo aberto em outro
 * programa). Nesse caso o dado continua usavel enquanto o sistema estiver
 * aberto, mas some ao fechar. Este objeto leva essa informacao do
 * repositorio ate a tela, passando pelo controller, sem o repositorio
 * conhecer nada de Swing.
 */
public final class ResultadoGravacao {

    /** Gravou nos arquivos, ou nao ha gravacao em arquivo ligada. */
    public static final ResultadoGravacao SUCESSO = new ResultadoGravacao(true, null);

    private final boolean gravado;
    private final String motivo;

    private ResultadoGravacao(boolean gravado, String motivo) {
        this.gravado = gravado;
        this.motivo = motivo;
    }

    public static ResultadoGravacao falha(String motivo) {
        return new ResultadoGravacao(false, motivo);
    }

    public boolean isGravado() {
        return gravado;
    }

    /** Detalhe tecnico do erro de escrita; null quando gravou. */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Mensagem para o usuario quando a gravacao falhou. Nao afirma que o dado
     * foi salvo e explica o que acontece com ele.
     *
     * @param acaoConcluida o que deu certo na memoria, ex.: "Cliente cadastrado"
     */
    public String avisoDeFalha(String acaoConcluida) {
        return acaoConcluida + " apenas na memória: não foi possível gravar o arquivo .txt."
                + " O registro será perdido ao fechar o programa.";
    }
}
