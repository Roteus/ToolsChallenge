package br.com.tools.pagamentos.common.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class MascaraCartaoTest {

    @ParameterizedTest
    @ValueSource(strings = {"4444********1234", "444455******1234", "4444*****1234"})
    void deveManterCartaoJaMascarado(String cartao) {
        assertThat(MascaraCartao.mascarar(cartao)).contains(cartao);
    }

    @ParameterizedTest
    @CsvSource({
            "4444555566661234,    4444********1234",
            "4444555661234,       4444*****1234",
            "444455556666123,     4444*******6123",
            "4444555566667771234, 4444***********1234"
    })
    void deveMascararNumeroCompleto(String numero, String esperado) {
        assertThat(MascaraCartao.mascarar(numero)).contains(esperado);
    }

    @ParameterizedTest
    @ValueSource(strings = {"4444555566661234", "4444********1234"})
    void deveSerIdempotente(String cartao) {
        String umaVez = MascaraCartao.mascarar(cartao).orElseThrow();

        assertThat(MascaraCartao.mascarar(umaVez)).contains(umaVez);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "4444",                 // curto demais
            "44445555666677778888", // longo demais (20)
            "4444-4444-4444-4444",  // separadores
            "abcd********mnop",     // letras
            "****************",     // só asteriscos
            "4444************"      // sem dígitos finais
    })
    void deveRejeitarFormatoInvalido(String cartao) {
        assertThat(MascaraCartao.mascarar(cartao)).isEmpty();
    }
}
