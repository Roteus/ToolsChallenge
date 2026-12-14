package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.FormaPagamentoInvalidaException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TipoPagamentoTest {

    @ParameterizedTest
    @CsvSource({
            "'AVISTA', AVISTA",
            "'PARCELADO LOJA', PARCELADO_LOJA",
            "'PARCELADO EMISSOR', PARCELADO_EMISSOR"
    })
    void deveConverterDescricaoDoContrato(String descricao, TipoPagamento esperado) {
        assertThat(TipoPagamento.fromDescricao(descricao)).isEqualTo(esperado);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"PARCELADO_LOJA", "avista", "CREDITO"})
    void deveRejeitarDescricaoDesconhecida(String descricao) {
        assertThatThrownBy(() -> TipoPagamento.fromDescricao(descricao))
                .isInstanceOf(FormaPagamentoInvalidaException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "AVISTA,            1, true",
            "AVISTA,            2, false",
            "PARCELADO_LOJA,    1, false",
            "PARCELADO_LOJA,    2, true",
            "PARCELADO_EMISSOR, 1, false",
            "PARCELADO_EMISSOR, 24, true"
    })
    void deveValidarParcelasNosLimitesDeCadaTipo(TipoPagamento tipo, int parcelas, boolean esperado) {
        assertThat(tipo.isParcelasValidas(parcelas)).isEqualTo(esperado);
    }
}
