package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.FormaPagamentoInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormaPagamentoTest {

    @ParameterizedTest
    @CsvSource({"AVISTA, 1", "PARCELADO_LOJA, 2", "PARCELADO_EMISSOR, 12"})
    void deveAceitarParcelasCompativeisComOTipo(TipoPagamento tipo, int parcelas) {
        assertThatCode(() -> new FormaPagamento(tipo, parcelas)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"AVISTA, 0", "AVISTA, 2", "PARCELADO_LOJA, 1", "PARCELADO_EMISSOR, 1", "PARCELADO_LOJA, -1"})
    void deveRejeitarParcelasIncompativeisComOTipo(TipoPagamento tipo, int parcelas) {
        assertThatThrownBy(() -> new FormaPagamento(tipo, parcelas))
                .isInstanceOf(FormaPagamentoInvalidaException.class);
    }

    @Test
    void deveRejeitarTipoNulo() {
        assertThatThrownBy(() -> new FormaPagamento(null, 1))
                .isInstanceOf(FormaPagamentoInvalidaException.class);
    }
}
