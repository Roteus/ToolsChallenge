package br.com.tools.pagamentos.pagamento.service;

import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;

public interface Autorizador {

    Autorizacao autorizar(SolicitacaoPagamento solicitacao);
}
