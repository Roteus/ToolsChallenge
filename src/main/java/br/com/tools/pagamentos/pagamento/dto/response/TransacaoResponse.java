package br.com.tools.pagamentos.pagamento.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"cartao", "id", "descricao", "formaPagamento"})
public record TransacaoResponse(
        String cartao,
        String id,
        DescricaoResponse descricao,
        FormaPagamentoResponse formaPagamento) {
}
