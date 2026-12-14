package br.com.tools.pagamentos.pagamento.exception;

import br.com.tools.pagamentos.common.exception.RecursoNaoEncontradoException;

public class PagamentoNaoEncontradoException extends RecursoNaoEncontradoException {

    public PagamentoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
