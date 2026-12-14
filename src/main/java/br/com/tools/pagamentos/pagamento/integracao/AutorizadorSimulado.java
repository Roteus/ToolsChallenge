package br.com.tools.pagamentos.pagamento.integracao;

import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.service.Autorizador;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class AutorizadorSimulado implements Autorizador {

    private static final int DIGITOS_NSU = 10;
    private static final int DIGITOS_CODIGO_AUTORIZACAO = 9;

    private final BigDecimal limiteAprovacao;

    public AutorizadorSimulado(@Value("${pagamentos.autorizador.limite-aprovacao}") BigDecimal limiteAprovacao) {
        this.limiteAprovacao = Objects.requireNonNull(limiteAprovacao, "limiteAprovacao é obrigatório");
    }

    @Override
    public Autorizacao autorizar(SolicitacaoPagamento solicitacao) {
        String nsu = gerarDigitos(DIGITOS_NSU);
        if (solicitacao.valor().compareTo(limiteAprovacao) > 0) {
            return Autorizacao.negada(nsu);
        }
        return Autorizacao.autorizada(nsu, gerarDigitos(DIGITOS_CODIGO_AUTORIZACAO));
    }

    private static String gerarDigitos(int quantidade) {
        ThreadLocalRandom aleatorio = ThreadLocalRandom.current();
        StringBuilder digitos = new StringBuilder(quantidade);
        for (int i = 0; i < quantidade; i++) {
            digitos.append(aleatorio.nextInt(10));
        }
        return digitos.toString();
    }
}
