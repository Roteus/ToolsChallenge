package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.common.util.MascaraCartao;
import br.com.tools.pagamentos.pagamento.exception.CartaoInvalidoException;
import br.com.tools.pagamentos.pagamento.exception.SolicitacaoInvalidaException;
import br.com.tools.pagamentos.pagamento.exception.ValorInvalidoException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Pattern;

public record SolicitacaoPagamento(String id,
                                   String cartao,
                                   BigDecimal valor,
                                   LocalDateTime dataHora,
                                   String estabelecimento,
                                   FormaPagamento formaPagamento) {

    // o id compõe a URL de consulta/estorno
    public static final String FORMATO_ID = "[A-Za-z0-9_-]{1,50}";
    public static final int TAMANHO_MAXIMO_ESTABELECIMENTO = 255;

    private static final Pattern PADRAO_ID = Pattern.compile(FORMATO_ID);
    private static final int CASAS_DECIMAIS = 2;

    public SolicitacaoPagamento {
        if (id == null || !PADRAO_ID.matcher(id).matches()) {
            throw new SolicitacaoInvalidaException(
                    "id deve ter de 1 a 50 caracteres, apenas letras, números, '-' ou '_'");
        }
        if (MascaraCartao.mascarar(cartao).isEmpty()) {
            throw new CartaoInvalidoException("Número do cartão em formato inválido");
        }
        valor = validarValor(valor);
        Objects.requireNonNull(dataHora, "dataHora é obrigatória");
        if (estabelecimento == null || estabelecimento.isBlank()
                || estabelecimento.length() > TAMANHO_MAXIMO_ESTABELECIMENTO) {
            throw new SolicitacaoInvalidaException(
                    "estabelecimento é obrigatório e deve ter no máximo 255 caracteres");
        }
        Objects.requireNonNull(formaPagamento, "formaPagamento é obrigatória");
    }

    public String cartaoMascarado() {
        return MascaraCartao.mascarar(cartao).orElseThrow();
    }

    // não expor o número do cartão em log
    @Override
    public String toString() {
        return "SolicitacaoPagamento[id=%s, cartao=%s, valor=%s, dataHora=%s, estabelecimento=%s, formaPagamento=%s]"
                .formatted(id, cartaoMascarado(), valor, dataHora, estabelecimento, formaPagamento);
    }

    private static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new ValorInvalidoException("Valor deve ser maior que zero");
        }
        if (valor.stripTrailingZeros().scale() > CASAS_DECIMAIS) {
            throw new ValorInvalidoException("Valor deve ter no máximo duas casas decimais");
        }
        return valor.setScale(CASAS_DECIMAIS);
    }
}
