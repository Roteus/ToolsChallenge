package br.com.tools.pagamentos.common.exception;

public abstract class RegraNegocioException extends RuntimeException {

    protected RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
