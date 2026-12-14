package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RegraNegocioException;

public class DataHoraInvalidaException extends RegraNegocioException {

    public DataHoraInvalidaException(String mensagem) {
        super(mensagem);
    }
}
