package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RegraNegocioException;

public class FormaPagamentoInvalidaException extends RegraNegocioException {

    public FormaPagamentoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
