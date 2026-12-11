package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.common.exception.FormaPagamentoInvalidaException;

import java.util.Arrays;

public enum TipoPagamento {

    AVISTA("AVISTA", 1, 1),
    PARCELADO_LOJA("PARCELADO LOJA", 2, Integer.MAX_VALUE),
    PARCELADO_EMISSOR("PARCELADO EMISSOR", 2, Integer.MAX_VALUE);

    private final String descricao;
    private final int minparcelas;
    private final int maxParcelas;

    TipoPagamento(String descricao, int minparcelas, int maxParcelas) {
        this.descricao = descricao;
        this.minparcelas = minparcelas;
        this.maxParcelas = maxParcelas;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isParcelasValidas(int parcelas){
        return parcelas >= this.minparcelas && parcelas <= this.maxParcelas;
    }

    public static TipoPagamento fromDescricao(String descricao){
        return Arrays.stream(values()).filter(tipo -> tipo.descricao.equals(descricao))
                .findFirst().orElseThrow(() -> new FormaPagamentoInvalidaException("Tipo de Pagamento inválido: " + descricao));
    }
}
