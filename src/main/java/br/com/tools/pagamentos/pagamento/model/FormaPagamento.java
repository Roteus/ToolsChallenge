package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.FormaPagamentoInvalidaException;

public record FormaPagamento(TipoPagamento tipoPagamento, int parcelas) {

    public FormaPagamento {
        if(tipoPagamento == null){
            throw new FormaPagamentoInvalidaException("Tipo de pagamento é obrigatório");
        }
        if(!tipoPagamento.isParcelasValidas(parcelas)){
            throw new FormaPagamentoInvalidaException(
                    "Quantidade de parcelas inválida para %s: %d".formatted(tipoPagamento.getDescricao(), parcelas));
        }
    }
}
