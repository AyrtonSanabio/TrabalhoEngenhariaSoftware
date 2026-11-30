package br.com.f2a.concessionaria.repository.jdbc;

import java.sql.SQLException;

final class ErroBanco {

    private ErroBanco() {
    }

    static IllegalArgumentException converter(SQLException erro, String operacao) {
        String mensagem = erro.getMessage() == null ? "" : erro.getMessage();
        if (mensagem.contains("UNIQUE constraint failed")) {
            return new IllegalArgumentException("Já existe outro registro com o mesmo identificador.", erro);
        }
        if (mensagem.contains("FOREIGN KEY constraint failed")) {
            return new IllegalArgumentException(
                    "O registro possui vínculo com uma venda e não pode ser excluído.", erro);
        }
        if (mensagem.contains("CHECK constraint failed") || mensagem.contains("NOT NULL constraint failed")) {
            return new IllegalArgumentException("Os dados informados violam uma regra do banco.", erro);
        }
        return new IllegalArgumentException("Não foi possível " + operacao + ": " + mensagem, erro);
    }
}
