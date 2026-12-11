package br.com.tools.pagamentos.common.exception;

public class FormaPagamentoInvalidaException extends RegraNegocioException {
    public FormaPagamentoInvalidaException(String message) {
        super(message);
    }
}
