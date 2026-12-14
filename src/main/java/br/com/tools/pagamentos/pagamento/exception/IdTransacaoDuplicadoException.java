package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.ConflitoException;

public class IdTransacaoDuplicadoException extends ConflitoException {

    public IdTransacaoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
