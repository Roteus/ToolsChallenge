package br.com.tools.pagamentos.pagamento.controller;

import br.com.tools.pagamentos.pagamento.exception.EstornoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import br.com.tools.pagamentos.pagamento.exception.IdTransacaoDuplicadoException;
import br.com.tools.pagamentos.pagamento.exception.PagamentoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.mapper.PagamentoMapper;
import br.com.tools.pagamentos.pagamento.model.FormaPagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.TipoPagamento;
import br.com.tools.pagamentos.pagamento.service.PagamentoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.ID;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static br.com.tools.pagamentos.pagamento.RequisicaoJson.contrato;
import static br.com.tools.pagamentos.pagamento.RequisicaoJson.umaRequisicao;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PagamentoController.class)
@Import(PagamentoMapper.class)
class PagamentoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PagamentoService service;

    @Test
    void devePagarERetornarOContratoDoEnunciado() throws Exception {
        given(service.pagar(any())).willReturn(umPagamento().build());

        pagar(contrato("pagamento-request.json"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/pagamentos/" + ID))
                .andExpect(content().json(contrato("pagamento-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    void deveConverterORequestNaSolicitacaoEnviadaAoServico() throws Exception {
        given(service.pagar(any())).willReturn(umPagamento().build());

        pagar(umaRequisicao().comTipo("PARCELADO EMISSOR").comParcelas("6").json())
                .andExpect(status().isCreated());

        ArgumentCaptor<SolicitacaoPagamento> captor = ArgumentCaptor.forClass(SolicitacaoPagamento.class);
        verify(service).pagar(captor.capture());
        SolicitacaoPagamento solicitacao = captor.getValue();
        assertThat(solicitacao.id()).isEqualTo(ID);
        assertThat(solicitacao.cartao()).isEqualTo("4444********1234");
        assertThat(solicitacao.valor()).isEqualTo(new BigDecimal("500.50"));
        assertThat(solicitacao.dataHora()).isEqualTo(LocalDateTime.of(2021, 5, 1, 18, 30, 0));
        assertThat(solicitacao.formaPagamento()).isEqualTo(new FormaPagamento(TipoPagamento.PARCELADO_EMISSOR, 6));
    }

    @Test
    void deveMontarLocationSemAQueryStringDaRequisicao() throws Exception {
        given(service.pagar(any())).willReturn(umPagamento().build());

        mockMvc.perform(post("/pagamentos").param("origem", "app")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(umaRequisicao().json()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/pagamentos/" + ID));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc/123", "abc?x=1", "abc 123", "123456789012345678901234567890123456789012345678901"})
    void deveRejeitarIdQueNaoPodeComporAURLDeConsulta(String id) throws Exception {
        pagar(umaRequisicao().comId(id).json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo").value(hasItems("transacao.id")));
        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar201ParaPagamentoNegado() throws Exception {
        given(service.pagar(any())).willReturn(umPagamento().negado().build());

        pagar(umaRequisicao().json())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transacao.descricao.status").value("NEGADO"))
                .andExpect(jsonPath("$.transacao.descricao.codigoAutorizacao").value(nullValue()));
    }

    @Test
    void deveListarCamposObrigatoriosAusentes() throws Exception {
        pagar(umaRequisicao().comCartao(null).comValor(null).comDataHora(null).comTipo(null).json())
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[*].campo").value(hasItems(
                        "transacao.cartao",
                        "transacao.descricao.valor",
                        "transacao.descricao.dataHora",
                        "transacao.formaPagamento.tipo")));
        verifyNoInteractions(service);
    }

    @Test
    void deveRejeitarRequisicaoSemTransacao() throws Exception {
        pagar("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("transacao"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "0.00", "10.001", "-5.00", "1,50"})
    void deveRejeitarValorInvalido(String valor) throws Exception {
        pagar(umaRequisicao().comValor(valor).json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo").value(hasItems("transacao.descricao.valor")));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"um", "1.5", "-1"})
    void deveRejeitarParcelasNaoNumericas(String parcelas) throws Exception {
        pagar(umaRequisicao().comParcelas(parcelas).json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[*].campo").value(hasItems("transacao.formaPagamento.parcelas")));
    }

    @Test
    void deveRejeitarTipoDePagamentoForaDoContrato() throws Exception {
        pagar(umaRequisicao().comTipo("PARCELADO_LOJA").json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("Tipo de pagamento inválido")));
        verifyNoInteractions(service);
    }

    @Test
    void deveRejeitarParcelasIncompativeisComOTipo() throws Exception {
        pagar(umaRequisicao().comTipo("AVISTA").comParcelas("3").json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("parcelas inválida")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"31/02/2021 10:00:00", "2021-05-01T18:30:00"})
    void deveRejeitarDataHoraInvalida(String dataHora) throws Exception {
        pagar(umaRequisicao().comDataHora(dataHora).json())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("dataHora inválida")));
    }

    @Test
    void deveRejeitarCartaoEmFormatoInvalidoSemExporONumero() throws Exception {
        pagar(umaRequisicao().comCartao("4444-5555-6666-1234").json())
                .andExpect(status().isBadRequest())
                .andExpect(content().string(not(containsString("4444-5555-6666-1234"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{ \"transacao\": ",                                    // JSON truncado
            "",                                                     // corpo ausente
            "{ \"transacao\": \"4444555566661234\" }",              // tipo incompatível com o contrato
            "{ \"transacao\": { \"cartao\": \"4444555566661234\" ]" // JSON inválido contendo o cartão
    })
    void deveRejeitarCorpoIlegivelEmPortuguesSemEcoarOConteudo(String corpo) throws Exception {
        pagar(corpo)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.detail").value(
                        "O corpo da requisição está ausente ou não é um JSON válido para este contrato."))
                .andExpect(content().string(not(containsString("4444555566661234"))));
        verifyNoInteractions(service);
    }

    @Test
    void deveRetornar409ParaIdDuplicado() throws Exception {
        given(service.pagar(any())).willThrow(new IdTransacaoDuplicadoException("Já existe uma transação com o id " + ID));

        pagar(umaRequisicao().json())
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(containsString(ID)));
    }

    @Test
    void deveConsultarPagamentoPorId() throws Exception {
        given(service.consultar(ID)).willReturn(umPagamento().build());

        mockMvc.perform(get("/pagamentos/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(contrato("pagamento-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    void deveRetornar404ParaPagamentoInexistente() throws Exception {
        given(service.consultar("999")).willThrow(new PagamentoNaoEncontradoException("Pagamento 999 não encontrado"));

        mockMvc.perform(get("/pagamentos/{id}", "999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Pagamento 999 não encontrado"));
    }

    @Test
    void deveListarPagamentosComTotalNoCabecalho() throws Exception {
        given(service.listar(1, 2)).willReturn(new PageImpl<>(
                List.of(umPagamento().build(), umPagamento().comId("2").negado().build()),
                PageRequest.of(1, 2), 7));

        mockMvc.perform(get("/pagamentos").param("pagina", "1").param("tamanho", "2"))
                .andExpect(status().isOk())
                .andExpect(header().string(PagamentoController.CABECALHO_TOTAL, "7"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].transacao.id").value(ID))
                .andExpect(jsonPath("$[1].transacao.descricao.status").value("NEGADO"));
    }

    @Test
    void deveUsarPaginacaoPadraoNaListagem() throws Exception {
        given(service.listar(0, 50)).willReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/pagamentos"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "101"})
    void deveRejeitarTamanhoDePaginaForaDoLimite(String tamanho) throws Exception {
        mockMvc.perform(get("/pagamentos").param("tamanho", tamanho))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("tamanho"))
                .andExpect(jsonPath("$.erros[0].mensagem").isNotEmpty());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "10000001", "2147483647"})
    void deveRejeitarPaginaForaDoLimite(String pagina) throws Exception {
        mockMvc.perform(get("/pagamentos").param("pagina", pagina))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("pagina"));
        verifyNoInteractions(service);
    }

    @Test
    void deveAceitarAMaiorPaginaPermitida() throws Exception {
        int maiorPagina = PagamentoController.PAGINA_MAXIMA;
        given(service.listar(maiorPagina, 100)).willReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/pagamentos")
                        .param("pagina", String.valueOf(maiorPagina))
                        .param("tamanho", "100"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "99999999999"})
    void deveRejeitarPaginaQueNaoEhUmNumeroInteiro(String pagina) throws Exception {
        mockMvc.perform(get("/pagamentos").param("pagina", pagina))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.erros[0].campo").value("pagina"));
        verifyNoInteractions(service);
    }

    @Test
    void deveEstornarERetornarOContratoDoEnunciado() throws Exception {
        given(service.estornar(ID)).willReturn(umPagamento().estornado());

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(contrato("estorno-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    void deveRetornar409ParaEstornoNaoPermitido() throws Exception {
        given(service.estornar(ID)).willThrow(new EstornoNaoPermitidoException("status atual é NEGADO"));

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("status atual é NEGADO"));
    }

    @Test
    void deveRetornar409ParaConflitoDeConcorrencia() throws Exception {
        given(service.estornar(ID)).willThrow(new ObjectOptimisticLockingFailureException("Pagamento", ID));

        mockMvc.perform(post("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito de concorrência"));
    }

    @Test
    void deveConsultarEstorno() throws Exception {
        given(service.consultarEstorno(ID)).willReturn(umPagamento().estornado());

        mockMvc.perform(get("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isOk())
                .andExpect(content().json(contrato("estorno-response.json"), JsonCompareMode.STRICT));
    }

    @Test
    void deveRetornar404QuandoPagamentoNaoPossuiEstorno() throws Exception {
        given(service.consultarEstorno(ID)).willThrow(new EstornoNaoEncontradoException("sem estorno"));

        mockMvc.perform(get("/pagamentos/{id}/estorno", ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void naoDeveExporDetalhesDeErroInesperado() throws Exception {
        given(service.consultar(ID)).willThrow(new IllegalStateException("detalhe interno sigiloso"));

        mockMvc.perform(get("/pagamentos/{id}", ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(content().string(not(containsString("sigiloso"))));
    }

    private ResultActions pagar(String json) throws Exception {
        return mockMvc.perform(post("/pagamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
