package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PagamentoTest {

    @Test
    void deveRegistrarPagamentoComDadosDaSolicitacaoEDaAutorizacao() {
        Pagamento pagamento = umPagamento().comFormaPagamento(TipoPagamento.PARCELADO_LOJA, 3).build();

        assertThat(pagamento.getId()).isEqualTo("100023568900001");
        assertThat(pagamento.getCartao()).isEqualTo("4444********1234");
        assertThat(pagamento.getValor()).isEqualTo(new BigDecimal("500.50"));
        assertThat(pagamento.getDataHora()).isEqualTo(LocalDateTime.of(2021, 5, 1, 18, 30, 0));
        assertThat(pagamento.getEstabelecimento()).isEqualTo("PetShop Mundo cão");
        assertThat(pagamento.getTipoPagamento()).isEqualTo(TipoPagamento.PARCELADO_LOJA);
        assertThat(pagamento.getParcelas()).isEqualTo(3);
        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(pagamento.getNsu()).isEqualTo("1234567890");
        assertThat(pagamento.getCodigoAutorizacao()).isEqualTo("147258369");
    }

    @Test
    void deveArmazenarApenasOCartaoMascarado() {
        Pagamento pagamento = umPagamento().comCartao("4444555566661234").build();

        assertThat(pagamento.getCartao()).isEqualTo("4444********1234");
    }

    @Test
    void deveRegistrarPagamentoNegadoSemCodigoDeAutorizacao() {
        Pagamento pagamento = umPagamento().negado().build();

        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.NEGADO);
        assertThat(pagamento.getCodigoAutorizacao()).isNull();
    }

    @Test
    void deveExigirSolicitacaoEAutorizacao() {
        assertThatThrownBy(() -> new Pagamento(null, umPagamento().autorizacao()))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Pagamento(umPagamento().solicitacao(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveEstornarPagamentoAutorizado() {
        Pagamento pagamento = umPagamento().build();

        pagamento.estornar();

        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        assertThat(pagamento.isEstornado()).isTrue();
    }

    @Test
    void naoDeveEstornarPagamentoNegado() {
        Pagamento pagamento = umPagamento().negado().build();

        assertThatThrownBy(pagamento::estornar)
                .isInstanceOf(EstornoNaoPermitidoException.class)
                .hasMessageContaining("NEGADO");
        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.NEGADO);
        assertThat(pagamento.isEstornado()).isFalse();
    }

    @Test
    void naoDeveEstornarPagamentoJaCancelado() {
        Pagamento pagamento = umPagamento().estornado();

        assertThatThrownBy(pagamento::estornar)
                .isInstanceOf(EstornoNaoPermitidoException.class)
                .hasMessageContaining("CANCELADO");
        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.CANCELADO);
    }
}
