package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.common.exception.FormaPagamentoInvalidaException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TipoPagamentoTest {

    @ParameterizedTest
    @CsvSource({
            "'AVISTA', AVISTA",
            "'PARCELADO LOJA', PARCELADO_LOJA",
            "'PARCELADO EMISSOR', PARCELADO_EMISSOR"
    })
    void deveConverterDescricaoDoContrato(String descricao, TipoPagamento tipoPagamento){
        assertThat(TipoPagamento.fromDescricao(descricao)).isEqualTo(tipoPagamento);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"PARCELADO_LOJA", "avista", "CREDITO"})
    void deveRejeitarDescricaoDesconhecida(String descricao){
        assertThatThrownBy(() -> TipoPagamento.fromDescricao(descricao)).isInstanceOf(FormaPagamentoInvalidaException.class);
    }
}
