package br.com.tools.pagamentos.pagamento.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record FormaPagamentoRequest(
        @NotBlank(message = "é obrigatório") String tipo,
        @NotBlank(message = "é obrigatório") @Pattern(regexp = "\\d{1,3}", message = "deve ser um número inteiro") String parcelas) {
}
