package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RecursoNaoEncontradoException;

public class EstornoNaoEncontradoException extends RecursoNaoEncontradoException {

    public EstornoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
