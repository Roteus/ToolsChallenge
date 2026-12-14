package br.com.tools.pagamentos.pagamento.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DescricaoRequest(
        @NotBlank(message = "é obrigatório")
        @Pattern(regexp = "\\d{1,13}(\\.\\d{1,2})?", message = "deve ser um número com até duas casas decimais, ex.: 500.50")
        @DecimalMin(value = "0.01", message = "deve ser maior que zero")
        String valor,

        @NotBlank(message = "é obrigatória")
        String dataHora,

        @NotBlank(message = "é obrigatório")
        @Size(max = 255, message = "deve ter no máximo 255 caracteres")
        String estabelecimento) {
}
