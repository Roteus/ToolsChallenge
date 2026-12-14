package br.com.tools.pagamentos.pagamento;

import br.com.tools.pagamentos.TestcontainersConfiguration;
import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.StatusTransacao;
import br.com.tools.pagamentos.pagamento.repository.PagamentoRepository;
import br.com.tools.pagamentos.pagamento.service.Autorizador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.CODIGO_AUTORIZACAO;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.ID;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.NSU;
import static br.com.tools.pagamentos.pagamento.RequisicaoJson.contrato;
import static br.com.tools.pagamentos.pagamento.RequisicaoJson.umaRequisicao;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PagamentoApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PagamentoRepository repository;

    @MockitoBean
    private Autorizador autorizador;

    @BeforeEach
    void preparar() {
        repository.deleteAll();
        given(autorizador.autorizar(any())).willReturn(Autorizacao.autorizada(NSU, CODIGO_AUTORIZACAO));
    }

    @Test
    void deveCumprirOContratoDoEnunciadoNoFluxoCompleto() throws Exception {
        String respostaPagamento = contrato("pagamento-response.json");
        String respostaEstorno = contrato("estorno-response.json");

        pagar(contrato("pagamento-request.json"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/pagamentos/" + ID))
                .andExpect(content().json(respostaPagamento, JsonCompareMode.STRICT));

        mockMvc.perform(get("/pagamentos/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(respostaPagamento, JsonCompareMode.STRICT));
        mockMvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(content().json("[" + respostaPagamento + "]", JsonCompareMode.STRICT));
        mockMvc.perform(get("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(respostaEstorno, JsonCompareMode.STRICT));
        mockMvc.perform(get("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(respostaEstorno, JsonCompareMode.STRICT));
        mockMvc.perform(get("/pagamentos/{id}", ID))
                .andExpect(jsonPath("$.transacao.descricao.status").value("CANCELADO"));

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isConflict());
        pagar(contrato("pagamento-request.json"))
                .andExpect(status().isConflict());

        verify(autorizador, times(1)).autorizar(any());
    }

    @Test
    void naoDeveEstornarPagamentoNegado() throws Exception {
        given(autorizador.autorizar(any())).willReturn(Autorizacao.negada(NSU));

        pagar(umaRequisicao().json())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.descricao.status").value("NEGADO"));

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isConflict());
        assertThat(repository.findById(ID).orElseThrow().getStatus()).isEqualTo(StatusTransacao.NEGADO);
    }

    @Test
    void deveEnviarOCartaoCompletoAoAutorizadorMasGravarApenasOMascarado() throws Exception {
        pagar(umaRequisicao().comCartao("4444555566661234").json())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.cartao").value("4444********1234"));

        ArgumentCaptor<SolicitacaoPagamento> enviada = ArgumentCaptor.forClass(SolicitacaoPagamento.class);
        verify(autorizador).autorizar(enviada.capture());
        assertThat(enviada.getValue().cartao()).isEqualTo("4444555566661234");
        assertThat(repository.findById(ID).orElseThrow().getCartao()).isEqualTo("4444********1234");
    }

    @Test
    void deveRecusarAnoComMaisDeQuatroDigitosSemChegarAoAutorizador() throws Exception {
        pagar(umaRequisicao().comDataHora("01/01/+300000 10:00:00").json())
                .andExpect(status().isBadRequest());

        verify(autorizador, never()).autorizar(any());
    }

    @Test
    void naoDeveGravarNemAutorizarRequisicaoInvalida() throws Exception {
        pagar(umaRequisicao().comTipo("AVISTA").comParcelas("3").json())
                .andExpect(status().isBadRequest());

        assertThat(repository.count()).isZero();
        verify(autorizador, times(0)).autorizar(any());
    }

    @Test
    void devePermitirNovaTentativaQuandoOAutorizadorFalha() throws Exception {
        given(autorizador.autorizar(any()))
                .willThrow(new IllegalStateException("autorizador indisponível"))
                .willReturn(Autorizacao.autorizada(NSU, CODIGO_AUTORIZACAO));

        pagar(umaRequisicao().json())
                .andExpect(status().isInternalServerError());
        pagar(umaRequisicao().json())
                .andExpect(status().isCreated());
    }

    @Test
    void deveRetornar404ParaPagamentoInexistente() throws Exception {
        mockMvc.perform(get("/pagamentos/{id}", "inexistente"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/pagamentos/{id}/estorno", "inexistente"))
                .andExpect(status().isNotFound());
    }

    private ResultActions pagar(String json) throws Exception {
        return mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
