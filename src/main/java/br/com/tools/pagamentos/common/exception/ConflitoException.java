package br.com.tools.pagamentos.common.exception;

public abstract class ConflitoException extends RuntimeException {

    protected ConflitoException(String mensagem) {
        super(mensagem);
    }
}
