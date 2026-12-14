package br.com.tools.pagamentos.common.util;

import java.util.Optional;
import java.util.regex.Pattern;

public final class MascaraCartao {

    private static final int TAMANHO_MINIMO = 13;
    private static final int TAMANHO_MAXIMO = 19;
    private static final int DIGITOS_VISIVEIS_INICIO = 4;
    private static final int DIGITOS_VISIVEIS_FIM = 4;

    private static final Pattern SOMENTE_DIGITOS = Pattern.compile("\\d+");
    private static final Pattern JA_MASCARADO = Pattern.compile("\\d{4,6}\\*+\\d{4}");

    private MascaraCartao(){

    }

    public static Optional<String> mascarar(String cartao){
        if(cartao == null || cartao.length() < TAMANHO_MINIMO || cartao.length() > TAMANHO_MAXIMO){
            return Optional.empty();
        }
        if(SOMENTE_DIGITOS.matcher(cartao).matches()){
            return Optional.of(ocultarDigitosCentrais(cartao));
        }
        if(JA_MASCARADO.matcher(cartao).matches()){
            return Optional.of(cartao);
        }
        return Optional.empty();
    }

    private static String ocultarDigitosCentrais(String cartao){
        int ocultos = cartao.length() - DIGITOS_VISIVEIS_INICIO - DIGITOS_VISIVEIS_FIM;
        return cartao.substring(0, DIGITOS_VISIVEIS_INICIO) + "*".repeat(ocultos) +
                cartao.substring(cartao.length() - DIGITOS_VISIVEIS_FIM);
    }
}
