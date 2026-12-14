package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.ConflitoException;

public class EstornoNaoPermitidoException extends ConflitoException {

    public EstornoNaoPermitidoException(String mensagem) {
        super(mensagem);
    }
}
