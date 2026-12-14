package br.com.tools.pagamentos.pagamento.mapper;

import br.com.tools.pagamentos.pagamento.dto.request.DescricaoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.FormaPagamentoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.PagamentoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.TransacaoRequest;
import br.com.tools.pagamentos.pagamento.dto.response.DescricaoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.FormaPagamentoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.PagamentoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.TransacaoResponse;
import br.com.tools.pagamentos.pagamento.exception.DataHoraInvalidaException;
import br.com.tools.pagamentos.pagamento.exception.FormaPagamentoInvalidaException;
import br.com.tools.pagamentos.pagamento.model.FormaPagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.TipoPagamento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PagamentoMapperTest {

    private final PagamentoMapper mapper = new PagamentoMapper();

    @Test
    void deveConverterContratoEmSolicitacao() {
        SolicitacaoPagamento solicitacao = mapper.toSolicitacao(
                requisicao("500.50", "01/05/2021 18:30:00", "PARCELADO LOJA", "3"));

        assertThat(solicitacao.id()).isEqualTo("100023568900001");
        assertThat(solicitacao.cartao()).isEqualTo("4444********1234");
        assertThat(solicitacao.valor()).isEqualTo(new BigDecimal("500.50"));
        assertThat(solicitacao.dataHora()).isEqualTo(LocalDateTime.of(2021, 5, 1, 18, 30, 0));
        assertThat(solicitacao.estabelecimento()).isEqualTo("PetShop Mundo cão");
        assertThat(solicitacao.formaPagamento()).isEqualTo(new FormaPagamento(TipoPagamento.PARCELADO_LOJA, 3));
    }

    @Test
    void deveAceitarDataBissextaValida() {
        SolicitacaoPagamento solicitacao = mapper.toSolicitacao(
                requisicao("10.00", "29/02/2024 23:59:59", "AVISTA", "1"));

        assertThat(solicitacao.dataHora()).isEqualTo(LocalDateTime.of(2024, 2, 29, 23, 59, 59));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "31/02/2021 10:00:00", // dia inexistente (o modo padrão ajustaria para 28/02)
            "29/02/2021 10:00:00", // 2021 não é bissexto
            "01/05/2021 24:00:00", // hora inexistente
            "01/05/2021",          // sem horário
            "2021-05-01T18:30:00", // formato ISO
            "1/5/2021 18:30:00",   // sem zeros à esquerda
            "01/01/+300000 10:00:00", // ano com sinal e mais de 4 dígitos
            "01/01/12345 10:00:00",   // ano com 5 dígitos
            "01/01/-2021 10:00:00",   // ano negativo
            "01/01/21 10:00:00"       // ano com 2 dígitos
    })
    void deveRejeitarDataHoraInvalida(String dataHora) {
        assertThatThrownBy(() -> mapper.toSolicitacao(requisicao("10.00", dataHora, "AVISTA", "1")))
                .isInstanceOf(DataHoraInvalidaException.class);
    }

    @Test
    void deveRejeitarTipoDePagamentoForaDoContrato() {
        assertThatThrownBy(() -> mapper.toSolicitacao(requisicao("10.00", "01/05/2021 18:30:00", "CREDITO", "1")))
                .isInstanceOf(FormaPagamentoInvalidaException.class);
    }

    @Test
    void deveConverterPagamentoNoFormatoDoContrato() {
        PagamentoResponse resposta = mapper.toResponse(
                umPagamento().comFormaPagamento(TipoPagamento.PARCELADO_EMISSOR, 10).build());

        assertThat(resposta).isEqualTo(new PagamentoResponse(new TransacaoResponse(
                "4444********1234",
                "100023568900001",
                new DescricaoResponse("500.50", "01/05/2021 18:30:00", "PetShop Mundo cão",
                        "1234567890", "147258369", "AUTORIZADO"),
                new FormaPagamentoResponse("PARCELADO EMISSOR", "10"))));
    }

    @Test
    void deveConverterPagamentoNegadoSemCodigoDeAutorizacao() {
        PagamentoResponse resposta = mapper.toResponse(umPagamento().negado().build());

        assertThat(resposta.transacao().descricao().status()).isEqualTo("NEGADO");
        assertThat(resposta.transacao().descricao().codigoAutorizacao()).isNull();
    }

    @Test
    void deveManterDuasCasasDecimaisNoValor() {
        PagamentoResponse resposta = mapper.toResponse(umPagamento().comValor("100").build());

        assertThat(resposta.transacao().descricao().valor()).isEqualTo("100.00");
    }

    private static PagamentoRequest requisicao(String valor, String dataHora, String tipo, String parcelas) {
        return new PagamentoRequest(new TransacaoRequest(
                "4444********1234",
                "100023568900001",
                new DescricaoRequest(valor, dataHora, "PetShop Mundo cão"),
                new FormaPagamentoRequest(tipo, parcelas)));
    }
}
