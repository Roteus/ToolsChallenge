package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RegraNegocioException;

public class SolicitacaoInvalidaException extends RegraNegocioException {

    public SolicitacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
