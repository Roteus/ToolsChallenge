package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RegraNegocioException;

public class ValorInvalidoException extends RegraNegocioException {

    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}
