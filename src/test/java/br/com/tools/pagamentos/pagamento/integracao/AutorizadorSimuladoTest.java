package br.com.tools.pagamentos.pagamento.integracao;

import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.StatusTransacao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AutorizadorSimuladoTest {

    private final AutorizadorSimulado autorizador = new AutorizadorSimulado(new BigDecimal("1000.00"));

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "500.50", "1000.00"})
    void deveAutorizarValoresAteOLimite(String valor) {
        Autorizacao autorizacao = autorizador.autorizar(umPagamento().comValor(valor).solicitacao());

        assertThat(autorizacao.status()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(autorizacao.nsu()).matches("\\d{10}");
        assertThat(autorizacao.codigoAutorizacao()).matches("\\d{9}");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1000.01", "15000.00"})
    void deveNegarValoresAcimaDoLimite(String valor) {
        Autorizacao autorizacao = autorizador.autorizar(umPagamento().comValor(valor).solicitacao());

        assertThat(autorizacao.status()).isEqualTo(StatusTransacao.NEGADO);
        assertThat(autorizacao.nsu()).matches("\\d{10}");
        assertThat(autorizacao.codigoAutorizacao()).isNull();
    }

    @Test
    void deveExigirLimiteDeAprovacao() {
        assertThatThrownBy(() -> new AutorizadorSimulado(null))
                .isInstanceOf(NullPointerException.class);
    }
}
