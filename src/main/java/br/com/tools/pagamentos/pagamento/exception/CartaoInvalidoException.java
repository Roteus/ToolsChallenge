package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RegraNegocioException;

public class CartaoInvalidoException extends RegraNegocioException {

    public CartaoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
