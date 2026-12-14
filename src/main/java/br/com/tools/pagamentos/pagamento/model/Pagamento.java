package br.com.tools.pagamentos.pagamento.model;

import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "pagamento")
public class Pagamento {

    @Id
    private String id;

    @Column(nullable = false, length = 19)
    private String cartao;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false)
    private String estabelecimento;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tipo_pagamento", nullable = false, length = 20)
    private TipoPagamento tipoPagamento;

    @Column(nullable = false)
    private int parcelas;

    @Column(nullable = false, length = 20)
    private String nsu;

    @Column(name = "codigo_autorizacao", length = 20)
    private String codigoAutorizacao;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private StatusTransacao status;

    @Version
    private Long versao;

    protected Pagamento() {
    }

    public Pagamento(SolicitacaoPagamento solicitacao, Autorizacao autorizacao) {
        Objects.requireNonNull(solicitacao, "solicitacao é obrigatória");
        Objects.requireNonNull(autorizacao, "autorizacao é obrigatória");
        this.id = solicitacao.id();
        this.cartao = solicitacao.cartaoMascarado();
        this.valor = solicitacao.valor();
        this.dataHora = solicitacao.dataHora();
        this.estabelecimento = solicitacao.estabelecimento();
        this.tipoPagamento = solicitacao.formaPagamento().tipoPagamento();
        this.parcelas = solicitacao.formaPagamento().parcelas();
        this.nsu = autorizacao.nsu();
        this.codigoAutorizacao = autorizacao.codigoAutorizacao();
        this.status = autorizacao.status();
    }

    public void estornar() {
        if (status != StatusTransacao.AUTORIZADO) {
            throw new EstornoNaoPermitidoException(
                    "Pagamento %s não pode ser estornado: status atual é %s".formatted(id, status));
        }
        status = StatusTransacao.CANCELADO;
    }

    public boolean isEstornado() {
        return status == StatusTransacao.CANCELADO;
    }

    public String getId() {
        return id;
    }

    public String getCartao() {
        return cartao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getEstabelecimento() {
        return estabelecimento;
    }

    public TipoPagamento getTipoPagamento() {
        return tipoPagamento;
    }

    public int getParcelas() {
        return parcelas;
    }

    public String getNsu() {
        return nsu;
    }

    public String getCodigoAutorizacao() {
        return codigoAutorizacao;
    }

    public StatusTransacao getStatus() {
        return status;
    }
}
