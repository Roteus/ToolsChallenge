package br.com.tools.pagamentos.pagamento;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class RequisicaoJson {

    private static final String MODELO = """
            {
              "transacao": {
                "cartao": %s,
                "id": %s,
                "descricao": {
                  "valor": %s,
                  "dataHora": %s,
                  "estabelecimento": %s
                },
                "formaPagamento": {
                  "tipo": %s,
                  "parcelas": %s
                }
              }
            }
            """;

    private String cartao = "4444********1234";
    private String id = PagamentoFixture.ID;
    private String valor = "500.50";
    private String dataHora = "01/05/2021 18:30:00";
    private String estabelecimento = "PetShop Mundo cão";
    private String tipo = "AVISTA";
    private String parcelas = "1";

    private RequisicaoJson() {
    }

    public static RequisicaoJson umaRequisicao() {
        return new RequisicaoJson();
    }

    public static String contrato(String arquivo) {
        try {
            return new ClassPathResource("contratos/" + arquivo).getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public RequisicaoJson comCartao(String cartao) {
        this.cartao = cartao;
        return this;
    }

    public RequisicaoJson comId(String id) {
        this.id = id;
        return this;
    }

    public RequisicaoJson comValor(String valor) {
        this.valor = valor;
        return this;
    }

    public RequisicaoJson comDataHora(String dataHora) {
        this.dataHora = dataHora;
        return this;
    }

    public RequisicaoJson comEstabelecimento(String estabelecimento) {
        this.estabelecimento = estabelecimento;
        return this;
    }

    public RequisicaoJson comTipo(String tipo) {
        this.tipo = tipo;
        return this;
    }

    public RequisicaoJson comParcelas(String parcelas) {
        this.parcelas = parcelas;
        return this;
    }

    public String json() {
        return MODELO.formatted(texto(cartao), texto(id), texto(valor), texto(dataHora),
                texto(estabelecimento), texto(tipo), texto(parcelas));
    }

    private static String texto(String valor) {
        return valor == null ? "null" : "\"" + valor + "\"";
    }
}
