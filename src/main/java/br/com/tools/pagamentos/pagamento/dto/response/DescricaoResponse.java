package br.com.tools.pagamentos.pagamento.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({"valor", "dataHora", "estabelecimento", "nsu", "codigoAutorizacao", "status"})
public record DescricaoResponse(
        String valor,
        String dataHora,
        String estabelecimento,
        String nsu,
        String codigoAutorizacao,
        String status) {
}
