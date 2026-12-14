package br.com.tools.pagamentos.pagamento;

import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.FormaPagamento;
import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.TipoPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class PagamentoFixture {

    public static final String ID = "100023568900001";
    public static final String NSU = "1234567890";
    public static final String CODIGO_AUTORIZACAO = "147258369";

    private String id = ID;
    private String cartao = "4444********1234";
    private String valor = "500.50";
    private LocalDateTime dataHora = LocalDateTime.of(2021, 5, 1, 18, 30, 0);
    private String estabelecimento = "PetShop Mundo cão";
    private TipoPagamento tipoPagamento = TipoPagamento.AVISTA;
    private int parcelas = 1;
    private Autorizacao autorizacao = Autorizacao.autorizada(NSU, CODIGO_AUTORIZACAO);

    private PagamentoFixture() {
    }

    public static PagamentoFixture umPagamento() {
        return new PagamentoFixture();
    }

    public PagamentoFixture comId(String id) {
        this.id = id;
        return this;
    }

    public PagamentoFixture comCartao(String cartao) {
        this.cartao = cartao;
        return this;
    }

    public PagamentoFixture comValor(String valor) {
        this.valor = valor;
        return this;
    }

    public PagamentoFixture comEstabelecimento(String estabelecimento) {
        this.estabelecimento = estabelecimento;
        return this;
    }

    public PagamentoFixture comDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
        return this;
    }

    public PagamentoFixture comFormaPagamento(TipoPagamento tipoPagamento, int parcelas) {
        this.tipoPagamento = tipoPagamento;
        this.parcelas = parcelas;
        return this;
    }

    public PagamentoFixture negado() {
        this.autorizacao = Autorizacao.negada(NSU);
        return this;
    }

    public SolicitacaoPagamento solicitacao() {
        return new SolicitacaoPagamento(id, cartao, valor == null ? null : new BigDecimal(valor), dataHora,
                estabelecimento, new FormaPagamento(tipoPagamento, parcelas));
    }

    public Autorizacao autorizacao() {
        return autorizacao;
    }

    public Pagamento build() {
        return new Pagamento(solicitacao(), autorizacao);
    }

    public Pagamento estornado() {
        Pagamento pagamento = build();
        pagamento.estornar();
        return pagamento;
    }
}
