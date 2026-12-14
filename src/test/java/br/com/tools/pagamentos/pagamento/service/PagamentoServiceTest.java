package br.com.tools.pagamentos.pagamento.service;

import br.com.tools.pagamentos.pagamento.exception.EstornoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import br.com.tools.pagamentos.pagamento.exception.IdTransacaoDuplicadoException;
import br.com.tools.pagamentos.pagamento.exception.PagamentoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.StatusTransacao;
import br.com.tools.pagamentos.pagamento.repository.PagamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;
import java.util.Optional;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.ID;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository repository;

    @Mock
    private Autorizador autorizador;

    @InjectMocks
    private PagamentoService service;

    private final Autorizacao autorizada = Autorizacao.autorizada("1234567890", "147258369");

    @Test
    void deveAutorizarEGravarOPagamento() {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();
        given(autorizador.autorizar(solicitacao)).willReturn(autorizada);
        given(repository.saveAndFlush(any())).willAnswer(invocacao -> invocacao.getArgument(0));

        Pagamento pagamento = service.pagar(solicitacao);

        assertThat(pagamento.getId()).isEqualTo(ID);
        assertThat(pagamento.getStatus()).isEqualTo(StatusTransacao.AUTORIZADO);
        assertThat(pagamento.getCodigoAutorizacao()).isEqualTo("147258369");

        InOrder ordem = inOrder(repository, autorizador);
        ordem.verify(repository).existsById(ID);
        ordem.verify(autorizador).autorizar(solicitacao);
        ordem.verify(repository).saveAndFlush(pagamento);
    }

    @Test
    void deveRegistrarPagamentoNegadoPeloAutorizador() {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();
        given(autorizador.autorizar(solicitacao)).willReturn(Autorizacao.negada("1234567890"));
        given(repository.saveAndFlush(any())).willAnswer(invocacao -> invocacao.getArgument(0));

        assertThat(service.pagar(solicitacao).getStatus()).isEqualTo(StatusTransacao.NEGADO);
    }

    @Test
    void naoDeveAutorizarQuandoOIdJaExiste() {
        given(repository.existsById(ID)).willReturn(true);

        assertThatThrownBy(() -> service.pagar(umPagamento().solicitacao()))
                .isInstanceOf(IdTransacaoDuplicadoException.class)
                .hasMessageContaining(ID);
        verifyNoInteractions(autorizador);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deveInformarIdDuplicadoQuandoOutraRequisicaoGravouPrimeiro() {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();
        given(repository.existsById(ID)).willReturn(false, true);
        given(autorizador.autorizar(solicitacao)).willReturn(autorizada);
        given(repository.saveAndFlush(any())).willThrow(new DataIntegrityViolationException("pk_pagamento"));

        assertThatThrownBy(() -> service.pagar(solicitacao))
                .isInstanceOf(IdTransacaoDuplicadoException.class)
                .hasMessageContaining(ID);
    }

    @Test
    void deveRepassarViolacaoDeIntegridadeQueNaoSejaIdDuplicado() {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();
        DataIntegrityViolationException violacao = new DataIntegrityViolationException("ck_pagamento_valor");
        given(autorizador.autorizar(solicitacao)).willReturn(autorizada);
        given(repository.saveAndFlush(any())).willThrow(violacao);

        assertThatThrownBy(() -> service.pagar(solicitacao)).isSameAs(violacao);
    }

    @Test
    void naoDeveGravarQuandoOAutorizadorFalha() {
        SolicitacaoPagamento solicitacao = umPagamento().solicitacao();
        IllegalStateException falha = new IllegalStateException("autorizador indisponível");
        given(autorizador.autorizar(solicitacao)).willThrow(falha);

        assertThatThrownBy(() -> service.pagar(solicitacao)).isSameAs(falha);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deveConsultarPagamentoPorId() {
        Pagamento pagamento = umPagamento().build();
        given(repository.findById(ID)).willReturn(Optional.of(pagamento));

        assertThat(service.consultar(ID)).isSameAs(pagamento);
    }

    @Test
    void deveFalharAoConsultarPagamentoInexistente() {
        given(repository.findById("inexistente")).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.consultar("inexistente"))
                .isInstanceOf(PagamentoNaoEncontradoException.class)
                .hasMessageContaining("inexistente");
    }

    @Test
    void deveListarDoMaisRecenteParaOMaisAntigo() {
        Page<Pagamento> pagina = new PageImpl<>(List.of(umPagamento().build()));
        given(repository.findAll(any(Pageable.class))).willReturn(pagina);

        Page<Pagamento> resultado = service.listar(2, 10);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(captor.capture());
        Pageable pageable = captor.getValue();
        assertThat(resultado).isSameAs(pagina);
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(10);
        assertThat(pageable.getSort().getOrderFor("dataHora").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void deveEstornarPagamentoAutorizado() {
        Pagamento pagamento = umPagamento().build();
        given(repository.findById(ID)).willReturn(Optional.of(pagamento));
        given(repository.saveAndFlush(pagamento)).willReturn(pagamento);

        Pagamento estornado = service.estornar(ID);

        assertThat(estornado.getStatus()).isEqualTo(StatusTransacao.CANCELADO);
        verify(repository).saveAndFlush(pagamento);
    }

    @Test
    void naoDeveGravarEstornoNaoPermitido() {
        given(repository.findById(ID)).willReturn(Optional.of(umPagamento().negado().build()));

        assertThatThrownBy(() -> service.estornar(ID))
                .isInstanceOf(EstornoNaoPermitidoException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deveFalharAoEstornarPagamentoInexistente() {
        given(repository.findById(ID)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.estornar(ID))
                .isInstanceOf(PagamentoNaoEncontradoException.class);
    }

    @Test
    void deveRecusarEstornoQuandoOutroEstornoSimultaneoVenceu() {
        Pagamento pagamento = umPagamento().build();
        given(repository.findById(ID)).willReturn(Optional.of(pagamento));
        given(repository.saveAndFlush(pagamento))
                .willThrow(new ObjectOptimisticLockingFailureException(Pagamento.class, ID));

        assertThatThrownBy(() -> service.estornar(ID))
                .isInstanceOf(EstornoNaoPermitidoException.class)
                .hasMessageContaining("simultânea");
    }

    @Test
    void deveConsultarEstornoDePagamentoCancelado() {
        Pagamento pagamento = umPagamento().estornado();
        given(repository.findById(ID)).willReturn(Optional.of(pagamento));

        assertThat(service.consultarEstorno(ID)).isSameAs(pagamento);
    }

    @Test
    void deveInformarQuePagamentoNaoPossuiEstorno() {
        given(repository.findById(ID)).willReturn(Optional.of(umPagamento().build()));

        assertThatThrownBy(() -> service.consultarEstorno(ID))
                .isInstanceOf(EstornoNaoEncontradoException.class);
    }
}
