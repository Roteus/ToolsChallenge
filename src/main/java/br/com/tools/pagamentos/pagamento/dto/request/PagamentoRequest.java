package br.com.tools.pagamentos.pagamento.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record PagamentoRequest(
        @NotNull(message = "é obrigatória") @Valid TransacaoRequest transacao) {
}
