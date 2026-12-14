package br.com.tools.pagamentos.pagamento.dto.request;

import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record TransacaoRequest(
        @NotBlank(message = "é obrigatório") String cartao,
        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = SolicitacaoPagamento.FORMATO_ID,
                message = "deve ter de 1 a 50 caracteres, apenas letras, números, '-' ou '_'")
        String id,
        @NotNull(message = "é obrigatória") @Valid DescricaoRequest descricao,
        @NotNull(message = "é obrigatória") @Valid FormaPagamentoRequest formaPagamento) {
}
