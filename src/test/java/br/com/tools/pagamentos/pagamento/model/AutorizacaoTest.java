package br.com.tools.pagamentos.pagamento.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AutorizacaoTest {

    @Test
    void deveCriarAutorizacaoAprovada() {
        Autorizacao autorizacao = Autorizacao.autorizada("1234567890", "147258369");

        assertThat(autorizacao.status()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(autorizacao.codigoAutorizacao()).isEqualTo("147258369");
    }

    @Test
    void deveCriarAutorizacaoNegadaSemCodigo() {
        Autorizacao autorizacao = Autorizacao.negada("1234567890");

        assertThat(autorizacao.status()).isEqualTo(StatusTransacao.NEGADO);
        assertThat(autorizacao.codigoAutorizacao()).isNull();
    }

    @Test
    void naoDeveExistirAutorizacaoAprovadaSemCodigo() {
        assertThatThrownBy(() -> new Autorizacao(StatusTransacao.AUTORIZADO, "1234567890", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void naoDeveExistirAutorizacaoNegadaComCodigo() {
        assertThatThrownBy(() -> new Autorizacao(StatusTransacao.NEGADO, "1234567890", "147258369"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void naoDeveExistirAutorizacaoQueNascaCancelada() {
        assertThatThrownBy(() -> new Autorizacao(StatusTransacao.CANCELADO, "1234567890", "147258369"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void naoDeveExistirAutorizacaoSemStatusOuNsu() {
        assertThatThrownBy(() -> new Autorizacao(null, "1234567890", "147258369"))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Autorizacao(StatusTransacao.NEGADO, null, null))
                .isInstanceOf(NullPointerException.class);
    }
}
