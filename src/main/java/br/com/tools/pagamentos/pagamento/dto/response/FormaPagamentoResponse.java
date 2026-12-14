package br.com.tools.pagamentos.pagamento.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"tipo", "parcelas"})
public record FormaPagamentoResponse(String tipo, String parcelas) {
}
