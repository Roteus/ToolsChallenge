package br.com.tools.pagamentos.pagamento.model;

import java.util.Objects;

public record Autorizacao(StatusTransacao status, String nsu, String codigoAutorizacao) {

    public Autorizacao{
        Objects.requireNonNull(status, "status é obrigatório");
        Objects.requireNonNull(nsu, "nsu é obrigatório");
        if(status == StatusTransacao.CANCELADO) {
            throw new IllegalArgumentException("Uma autorização não pode nascer cancelada");
        }
        if(status == StatusTransacao.AUTORIZADO && codigoAutorizacao == null){
            throw new IllegalArgumentException("Transação autorizada exige código de autorização");
        }
        if(status == StatusTransacao.NEGADO && codigoAutorizacao != null){
            throw new IllegalArgumentException("Transação negada não pode ter código de autorização");
        }
    }

    public static Autorizacao autorizada(String nsu, String codigoAutorizacao){
        return new Autorizacao(StatusTransacao.AUTORIZADO, nsu, codigoAutorizacao);
    }

    public static Autorizacao negada(String nsu){
        return new Autorizacao(StatusTransacao.NEGADO, nsu, null);
    }
}
