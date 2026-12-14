package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.CartaoInvalidoException;
import br.com.tools.pagamentos.pagamento.exception.SolicitacaoInvalidaException;
import br.com.tools.pagamentos.pagamento.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SolicitacaoPagamentoTest {

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01", "-100"})
    void deveRejeitarValorNaoPositivo(String valor) {
        assertThatThrownBy(() -> umPagamento().comValor(valor).solicitacao())
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveRejeitarValorNulo() {
        assertThatThrownBy(() -> umPagamento().comValor(null).solicitacao())
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void deveRejeitarValorComMaisDeDuasCasasDecimais() {
        assertThatThrownBy(() -> umPagamento().comValor("10.001").solicitacao())
                .isInstanceOf(ValorInvalidoException.class);
    }

    @ParameterizedTest
    @CsvSource({"0.01, 0.01", "500.5, 500.50", "10.500, 10.50", "100, 100.00"})
    void deveNormalizarValorParaDuasCasasDecimaisSemArredondar(String informado, String esperado) {
        SolicitacaoPagamento solicitacao = umPagamento().comValor(informado).solicitacao();

        assertThat(solicitacao.valor()).isEqualTo(new BigDecimal(esperado));
    }

    @Test
    void deveManterOCartaoComoRecebidoParaOAutorizadorEOferecerAVersaoMascarada() {
        SolicitacaoPagamento solicitacao = umPagamento().comCartao("4444555566661234").solicitacao();

        assertThat(solicitacao.cartao()).isEqualTo("4444555566661234");
        assertThat(solicitacao.cartaoMascarado()).isEqualTo("4444********1234");
    }

    @Test
    void deveAceitarCartaoJaMascarado() {
        SolicitacaoPagamento solicitacao = umPagamento().comCartao("4444********1234").solicitacao();

        assertThat(solicitacao.cartao()).isEqualTo("4444********1234");
        assertThat(solicitacao.cartaoMascarado()).isEqualTo("4444********1234");
    }

    @Test
    void naoDeveExporONumeroCompletoDoCartaoNoToString() {
        SolicitacaoPagamento solicitacao = umPagamento().comCartao("4444555566661234").solicitacao();

        assertThat(solicitacao.toString())
                .doesNotContain("4444555566661234")
                .contains("4444********1234")
                .contains("100023568900001");
    }

    @Test
    void deveRejeitarCartaoEmFormatoInvalidoSemExporONumeroNaMensagem() {
        assertThatThrownBy(() -> umPagamento().comCartao("4444-5555").solicitacao())
                .isInstanceOf(CartaoInvalidoException.class)
                .hasMessageNotContaining("4444-5555");
    }

    @ParameterizedTest
    @ValueSource(strings = {"100023568900001", "TX-2021_05", "a"})
    void deveAceitarIdComCaracteresSegurosParaURL(String id) {
        assertThat(umPagamento().comId(id).solicitacao().id()).isEqualTo(id);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"abc/123", "abc?x=1", "abc#1", "abc 123", "abc;1", "ação",
            "123456789012345678901234567890123456789012345678901"})
    void deveRejeitarIdQueNaoPodeComporAURLDeConsulta(String id) {
        assertThatThrownBy(() -> umPagamento().comId(id).solicitacao())
                .isInstanceOf(SolicitacaoInvalidaException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void deveRejeitarEstabelecimentoEmBranco(String estabelecimento) {
        assertThatThrownBy(() -> umPagamento().comEstabelecimento(estabelecimento).solicitacao())
                .isInstanceOf(SolicitacaoInvalidaException.class);
    }

    @Test
    void deveRejeitarEstabelecimentoMaiorQueAColuna() {
        assertThatThrownBy(() -> umPagamento().comEstabelecimento("x".repeat(256)).solicitacao())
                .isInstanceOf(SolicitacaoInvalidaException.class);
        assertThat(umPagamento().comEstabelecimento("x".repeat(255)).solicitacao().estabelecimento()).hasSize(255);
    }

    @Test
    void deveExigirDataHoraEFormaPagamento() {
        assertThatThrownBy(() -> umPagamento().comDataHora(null).solicitacao())
                .isInstanceOf(NullPointerException.class);
    }
}
